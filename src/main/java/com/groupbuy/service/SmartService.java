package com.groupbuy.service;

import com.groupbuy.dto.response.ProductRecommendResponse;
import com.groupbuy.dto.response.SalesForecastResponse;

import java.util.List;

/**
 * 智能算法服务接口
 * 提供销量预测和智能推荐功能
 */
public interface SmartService {

    /**
     * 销量预测 — 基于加权移动平均 + 指数平滑算法
     * @param productId 商品ID（可选，为空则预测所有热销商品）
     * @param days 预测天数（默认7天）
     * @return 预测结果列表
     */
    List<SalesForecastResponse> forecastSales(Long productId, Integer days);

    /**
     * 智能推荐 — 基于协同过滤 + 热度加权算法
     * @param userId 用户ID（可选，为空则返回全局热门推荐）
     * @param limit 推荐数量
     * @return 推荐商品列表
     */
    List<ProductRecommendResponse> recommendProducts(Long userId, Integer limit);

    /**
     * 库存补货建议 — 基于销量预测结果的智能补货
     * @param threshold 安全库存天数（默认3天）
     * @return 需要补货的商品及建议补货量
     */
    List<SalesForecastResponse> restockSuggestion(Integer threshold);
}
