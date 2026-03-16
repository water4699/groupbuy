package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 团购活动详情响应DTO
 */
@Data
public class ActivityDetailResponse {

    /** 活动ID */
    private Long id;

    /** 活动标题 */
    private String title;

    /** 活动描述 */
    private String description;

    /** 活动封面图 */
    private String coverImage;

    /** 团长信息 */
    private LeaderResponse leader;

    /** 活动开始时间 */
    private LocalDateTime startTime;

    /** 活动结束时间 */
    private LocalDateTime endTime;

    /** 最低成团人数 */
    private Integer minGroupSize;

    /** 当前参团人数 */
    private Integer currentSize;

    /** 活动状态 */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 配送地址 */
    private String deliveryAddress;

    /** 预计配送时间 */
    private LocalDateTime deliveryTime;

    /** 活动商品列表 */
    private List<ActivityProductResponse> products;

    /**
     * 活动商品响应
     */
    @Data
    public static class ActivityProductResponse {
        /** 商品ID */
        private Long productId;
        /** 商品名称 */
        private String productName;
        /** 商品图片 */
        private String productImage;
        /** 原价 */
        private BigDecimal originalPrice;
        /** 活动价格 */
        private BigDecimal activityPrice;
        /** 活动库存 */
        private Integer activityStock;
        /** 已售数量 */
        private Integer soldQuantity;
        /** 限购数量 */
        private Integer limitQuantity;
    }
}
