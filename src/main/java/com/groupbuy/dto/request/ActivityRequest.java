package com.groupbuy.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 团购活动请求DTO
 */
@Data
public class ActivityRequest {

    /** 活动标题 */
    @NotBlank(message = "活动标题不能为空")
    private String title;

    /** 活动描述 */
    private String description;

    /** 活动封面图 */
    private String coverImage;

    /** 活动开始时间 */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /** 活动结束时间 */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /** 最低成团人数 */
    private Integer minGroupSize;

    /** 配送地址/自提点 */
    private String deliveryAddress;

    /** 预计配送时间 */
    private LocalDateTime deliveryTime;

    /** 活动商品列表 */
    private List<ActivityProductItem> products;

    /**
     * 活动商品项
     */
    @Data
    public static class ActivityProductItem {
        /** 商品ID */
        private Long productId;
        /** 活动价格 */
        private java.math.BigDecimal activityPrice;
        /** 活动库存 */
        private Integer activityStock;
        /** 限购数量 */
        private Integer limitQuantity;
    }
}
