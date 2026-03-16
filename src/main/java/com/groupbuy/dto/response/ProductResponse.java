package com.groupbuy.dto.response;

import com.groupbuy.entity.Product;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品响应DTO
 */
@Data
public class ProductResponse {

    /** 商品ID */
    private Long id;

    /** 商品名称 */
    private String name;

    /** 商品描述 */
    private String description;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 商品主图URL */
    private String mainImage;

    /** 商品图片列表 */
    private String images;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 团购价 */
    private BigDecimal groupPrice;

    /** 库存数量 */
    private Integer stock;

    /** 销量 */
    private Integer sales;

    /** 单位 */
    private String unit;

    /** 商品状态 */
    private Integer status;

    /** 排序权重 */
    private Integer sortOrder;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /**
     * 从实体转换为响应DTO
     * @param product 商品实体
     * @return 商品响应DTO
     */
    public static ProductResponse fromEntity(Product product) {
        if (product == null) {
            return null;
        }
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setCategoryId(product.getCategoryId());
        response.setMainImage(product.getMainImage());
        response.setImages(product.getImages());
        response.setOriginalPrice(product.getOriginalPrice());
        response.setGroupPrice(product.getGroupPrice());
        response.setStock(product.getStock());
        response.setSales(product.getSales());
        response.setUnit(product.getUnit());
        response.setStatus(product.getStatus());
        response.setSortOrder(product.getSortOrder());
        response.setCreateTime(product.getCreateTime());
        response.setUpdateTime(product.getUpdateTime());
        return response;
    }
}
