package com.groupbuy.dto.response;

import com.groupbuy.entity.Order;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应DTO
 */
@Data
public class OrderResponse {

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 活动ID */
    private Long activityId;

    /** 活动标题 */
    private String activityTitle;

    /** 团长ID */
    private Long leaderId;

    /** 团长姓名 */
    private String leaderName;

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

    /**
     * 从实体转换为响应DTO
     * @param order 订单实体
     * @return 订单响应DTO
     */
    public static OrderResponse fromEntity(Order order) {
        if (order == null) {
            return null;
        }
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setUserId(order.getUserId());
        response.setActivityId(order.getActivityId());
        response.setLeaderId(order.getLeaderId());
        response.setTotalAmount(order.getTotalAmount());
        response.setPayAmount(order.getPayAmount());
        response.setStatus(order.getStatus());
        response.setStatusDesc(getStatusDesc(order.getStatus()));
        response.setReceiverName(order.getReceiverName());
        response.setReceiverPhone(order.getReceiverPhone());
        response.setReceiverAddress(order.getReceiverAddress());
        response.setRemark(order.getRemark());
        response.setCreateTime(order.getCreateTime());
        response.setPayTime(order.getPayTime());
        response.setDeliveryTime(order.getDeliveryTime());
        response.setCompleteTime(order.getCompleteTime());
        return response;
    }

    /**
     * 获取状态描述
     * @param status 状态码
     * @return 状态描述
     */
    public static String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "配送中";
            case 3: return "已完成";
            case 4: return "已取消";
            case 5: return "已退款";
            default: return "未知";
        }
    }
}
