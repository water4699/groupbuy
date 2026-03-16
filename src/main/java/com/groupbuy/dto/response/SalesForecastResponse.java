package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 销量预测响应DTO
 */
@Data
public class SalesForecastResponse {

    /** 商品ID */
    private Long productId;

    /** 商品名称 */
    private String productName;

    /** 历史销量数据（近7天每日销量） */
    private List<Integer> historySales;

    /** 预测未来7天每日销量 */
    private List<Integer> forecastSales;

    /** 预测总销量 */
    private Integer totalForecast;

    /** 建议补货量 */
    private Integer suggestRestock;

    /** 当前库存 */
    private Integer currentStock;

    /** 预测算法名称 */
    private String algorithm;

    /** 预测置信度 (0-1) */
    private BigDecimal confidence;
}
