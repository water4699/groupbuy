package com.groupbuy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupbuy.common.Result;
import com.groupbuy.dto.response.ProductRecommendResponse;
import com.groupbuy.dto.response.SalesForecastResponse;
import com.groupbuy.service.SmartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * 智能算法控制器
 * 所有算法由 Python Flask 微服务 (python-smart/) 提供，使用 scikit-learn 实现
 *
 * 算法清单:
 * - 销量预测: LinearRegression + RandomForest + ExponentialSmoothing (集成学习)
 * - 智能推荐: User-based CF + Item-based CF (cosine_similarity)
 * - 用户聚类: K-Means + Silhouette Score (自动选K)
 * - 库存优化: 基于预测结果的安全库存计算
 */
@Slf4j
@RestController
@RequestMapping("/api/smart")
@RequiredArgsConstructor
@Tag(name = "智能算法", description = "销量预测、智能推荐、用户聚类、库存优化（Python scikit-learn）")
public class SmartController {

    private final SmartService smartService;
    private final ObjectMapper objectMapper;

    @Value("${smart.python.url:http://localhost:5000}")
    private String pythonServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 销量预测
     * 算法: 线性回归 + 随机森林 + Holt双指数平滑 (加权集成)
     */
    @GetMapping("/forecast")
    @Operation(summary = "销量预测", description = "线性回归+随机森林+指数平滑 集成预测（Python scikit-learn）")
    public Result<List<SalesForecastResponse>> forecastSales(
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "7") Integer days) {
        log.info("销量预测请求: productId={}, days={}", productId, days);
        List<SalesForecastResponse> result = smartService.forecastSales(productId, days);
        return Result.success("预测完成", result);
    }

    /**
     * 智能推荐
     * 算法: User-based CF + Item-based CF 混合 (sklearn cosine_similarity)
     */
    @GetMapping("/recommend")
    @Operation(summary = "智能推荐", description = "余弦相似度协同过滤混合推荐（Python scikit-learn）")
    public Result<List<ProductRecommendResponse>> recommendProducts(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("智能推荐请求: userId={}, limit={}", userId, limit);
        List<ProductRecommendResponse> result = smartService.recommendProducts(userId, limit);
        return Result.success("推荐完成", result);
    }

    /**
     * 用户聚类分析
     * 算法: K-Means + StandardScaler + Silhouette Score 自动选K
     *
     * 直接透传 Python 微服务的聚类结果
     */
    @GetMapping("/cluster")
    @Operation(summary = "用户聚类", description = "K-Means用户分群分析（Python scikit-learn）")
    public Result<Object> clusterUsers(
            @RequestParam(required = false) Integer nClusters) {
        log.info("用户聚类请求: nClusters={}", nClusters);
        try {
            String url = pythonServiceUrl + "/api/cluster";
            if (nClusters != null) {
                url += "?n_clusters=" + nClusters;
            }
            String json = restTemplate.getForObject(url, String.class);
            Map<String, Object> response = objectMapper.readValue(json, Map.class);
            return Result.success("聚类分析完成", response.get("data"));
        } catch (Exception e) {
            log.error("调用Python聚类服务失败", e);
            return Result.error("聚类服务暂不可用，请确保Python微服务已启动");
        }
    }

    /**
     * 库存补货建议
     * 基于集成预测结果计算安全库存
     */
    @GetMapping("/restock")
    @Operation(summary = "库存补货建议", description = "基于集成预测的智能补货建议")
    public Result<List<SalesForecastResponse>> restockSuggestion(
            @RequestParam(defaultValue = "3") Integer safetyDays) {
        log.info("库存补货建议请求: safetyDays={}", safetyDays);
        List<SalesForecastResponse> result = smartService.restockSuggestion(safetyDays);
        return Result.success("分析完成", result);
    }
}
