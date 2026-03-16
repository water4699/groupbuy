package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 商品推荐响应DTO
 */
@Data
public class ProductRecommendResponse {

    /** 商品ID */
    private Long productId;

    /** 商品名称 */
    private String productName;

    /** 商品图片 */
    private String productImage;

    /** 团购价格 */
    private BigDecimal groupPrice;

    /** 总销量 */
    private Integer sales;

    /** 推荐分数 (0-100) */
    private BigDecimal score;

    /** 推荐理由 */
    private String reason;

    /** 推荐算法类型 */
    private String algorithmType;
}
