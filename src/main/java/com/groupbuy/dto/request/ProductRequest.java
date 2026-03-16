package com.groupbuy.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 商品请求DTO
 */
@Data
public class ProductRequest {

    /** 商品名称 */
    @NotBlank(message = "商品名称不能为空")
    private String name;

    /** 商品描述 */
    private String description;

    /** 分类ID */
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    /** 商品主图URL */
    private String mainImage;

    /** 商品图片列表（JSON数组） */
    private String images;

    /** 原价 */
    @NotNull(message = "原价不能为空")
    @Positive(message = "原价必须大于0")
    private BigDecimal originalPrice;

    /** 团购价 */
    @NotNull(message = "团购价不能为空")
    @Positive(message = "团购价必须大于0")
    private BigDecimal groupPrice;

    /** 库存数量 */
    @NotNull(message = "库存不能为空")
    private Integer stock;

    /** 单位 */
    private String unit;

    /** 排序权重 */
    private Integer sortOrder;
}
