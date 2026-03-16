package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情响应DTO
 */
@Data
public class OrderDetailResponse {

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 活动ID */
    private Long activityId;

    /** 团长ID */
    private Long leaderId;

    /** 用户信息 */
    private UserResponse user;

    /** 活动信息 */
    private ActivityResponse activity;

    /** 团长信息 */
    private LeaderResponse leader;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 订单状态 */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 订单备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 配送时间 */
    private LocalDateTime deliveryTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 订单明细列表 */
    private List<OrderItemResponse> items;

    /**
     * 订单明细响应
     */
    @Data
    public static class OrderItemResponse {
        /** 商品ID */
        private Long productId;
        /** 商品名称 */
        private String productName;
        /** 商品图片 */
        private String productImage;
        /** 购买单价 */
        private BigDecimal price;
        /** 购买数量 */
        private Integer quantity;
        /** 小计金额 */
        private BigDecimal subtotal;
    }
}
