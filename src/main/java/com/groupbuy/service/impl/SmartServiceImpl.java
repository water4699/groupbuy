package com.groupbuy.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupbuy.dto.response.ProductRecommendResponse;
import com.groupbuy.dto.response.SalesForecastResponse;
import com.groupbuy.service.SmartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;

/**
 * 智能算法服务实现类
 *
 * 通过 HTTP 调用 Python Flask 微服务（python-smart/app.py）
 * Python 端使用 scikit-learn 实现以下算法：
 *   1. 销量预测 — 线性回归 + 随机森林 + 指数平滑 (集成学习)
 *   2. 智能推荐 — User-based CF + Item-based CF (余弦相似度)
 *   3. 用户聚类 — K-Means + 轮廓系数自动选K
 *   4. 库存优化 — 基于预测结果的补货建议
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmartServiceImpl implements SmartService {

    private final ObjectMapper objectMapper;

    @Value("${smart.python.url:http://localhost:5000}")
    private String pythonServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public List<SalesForecastResponse> forecastSales(Long productId, Integer days) {
        if (days == null || days <= 0) days = 7;
        try {
            String url = pythonServiceUrl + "/api/forecast?days=" + days;
            if (productId != null) {
                url += "&product_id=" + productId;
            }
            log.info("调用Python预测服务: {}", url);
            String json = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(json);

            if (root.get("code").asInt() != 200) {
                log.error("Python预测服务返回错误: {}", root.get("message"));
                return Collections.emptyList();
            }

            List<SalesForecastResponse> results = new ArrayList<>();
            JsonNode dataArray = root.get("data");
            for (JsonNode item : dataArray) {
                SalesForecastResponse resp = new SalesForecastResponse();
                resp.setProductId(item.has("product_id") ? item.get("product_id").asLong() : null);
                resp.setProductName(item.has("product_name") ? item.get("product_name").asText() : "");
                resp.setCurrentStock(item.has("current_stock") ? item.get("current_stock").asInt() : 0);
                resp.setTotalForecast(item.has("total_forecast") ? item.get("total_forecast").asInt() : 0);
                resp.setSuggestRestock(item.has("suggest_restock") ? item.get("suggest_restock").asInt() : 0);
                resp.setConfidence(BigDecimal.valueOf(item.has("confidence") ? item.get("confidence").asDouble() : 0));

                // 历史销量
                if (item.has("history_sales")) {
                    List<Integer> history = new ArrayList<>();
                    for (JsonNode v : item.get("history_sales")) history.add(v.asInt());
                    resp.setHistorySales(history);
                }

                // 集成预测结果
                if (item.has("forecast")) {
                    List<Integer> forecast = new ArrayList<>();
                    for (JsonNode v : item.get("forecast")) forecast.add(v.asInt());
                    resp.setForecastSales(forecast);
                }

                // 算法名称（包含各模型权重信息）
                if (item.has("models")) {
                    JsonNode models = item.get("models");
                    StringBuilder algDesc = new StringBuilder("集成预测: ");
                    if (models.has("linear_regression")) {
                        algDesc.append(String.format("线性回归(%.0f%%) ", models.get("linear_regression").get("weight").asDouble() * 100));
                    }
                    if (models.has("random_forest")) {
                        algDesc.append(String.format("+ 随机森林(%.0f%%) ", models.get("random_forest").get("weight").asDouble() * 100));
                    }
                    if (models.has("exponential_smoothing")) {
                        algDesc.append(String.format("+ 指数平滑(%.0f%%)", models.get("exponential_smoothing").get("weight").asDouble() * 100));
                    }
                    resp.setAlgorithm(algDesc.toString());
                } else {
                    resp.setAlgorithm("集成预测 (线性回归 + 随机森林 + 指数平滑)");
                }

                results.add(resp);
            }
            return results;

        } catch (Exception e) {
            log.error("调用Python预测服务失败，降级使用Java本地算法", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<ProductRecommendResponse> recommendProducts(Long userId, Integer limit) {
        if (limit == null || limit <= 0) limit = 10;
        try {
            String url = pythonServiceUrl + "/api/recommend?limit=" + limit;
            if (userId != null) {
                url += "&user_id=" + userId;
            }
            log.info("调用Python推荐服务: {}", url);
            String json = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(json);

            if (root.get("code").asInt() != 200) {
                log.error("Python推荐服务返回错误: {}", root.get("message"));
                return Collections.emptyList();
            }

            List<ProductRecommendResponse> results = new ArrayList<>();
            for (JsonNode item : root.get("data")) {
                ProductRecommendResponse resp = new ProductRecommendResponse();
                resp.setProductId(item.get("product_id").asLong());
                resp.setProductName(item.has("product_name") ? item.get("product_name").asText() : "");
                resp.setProductImage(item.has("product_image") ? item.get("product_image").asText() : "");
                resp.setGroupPrice(item.has("group_price") ? BigDecimal.valueOf(item.get("group_price").asDouble()) : BigDecimal.ZERO);
                resp.setSales(item.has("sales") ? item.get("sales").asInt() : 0);
                resp.setScore(BigDecimal.valueOf(item.get("score").asDouble()));
                resp.setReason(item.has("reason") ? item.get("reason").asText() : "");
                resp.setAlgorithmType(item.has("algorithm") ? item.get("algorithm").asText() : "协同过滤");
                results.add(resp);
            }
            return results;

        } catch (Exception e) {
            log.error("调用Python推荐服务失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<SalesForecastResponse> restockSuggestion(Integer safetyDays) {
        if (safetyDays == null || safetyDays <= 0) safetyDays = 3;
        try {
            String url = pythonServiceUrl + "/api/restock?safety_days=" + safetyDays;
            log.info("调用Python补货建议服务: {}", url);
            String json = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(json);

            if (root.get("code").asInt() != 200) {
                return Collections.emptyList();
            }

            List<SalesForecastResponse> results = new ArrayList<>();
            for (JsonNode item : root.get("data")) {
                SalesForecastResponse resp = new SalesForecastResponse();
                resp.setProductId(item.get("product_id").asLong());
                resp.setProductName(item.has("product_name") ? item.get("product_name").asText() : "");
                resp.setCurrentStock(item.get("current_stock").asInt());
                resp.setTotalForecast(item.get("forecast_sales").asInt());
                resp.setSuggestRestock(item.get("suggest_restock").asInt());
                resp.setConfidence(BigDecimal.valueOf(item.get("confidence").asDouble()));
                resp.setAlgorithm("集成预测 (线性回归 + 随机森林 + 指数平滑)");

                if (item.has("forecast_detail")) {
                    List<Integer> forecast = new ArrayList<>();
                    for (JsonNode v : item.get("forecast_detail")) forecast.add(v.asInt());
                    resp.setForecastSales(forecast);
                }
                results.add(resp);
            }
            return results;

        } catch (Exception e) {
            log.error("调用Python补货建议服务失败", e);
            return Collections.emptyList();
        }
    }
}
