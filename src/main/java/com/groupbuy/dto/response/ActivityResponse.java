package com.groupbuy.dto.response;

import com.groupbuy.entity.GroupActivity;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团购活动响应DTO
 */
@Data
public class ActivityResponse {

    /** 活动ID */
    private Long id;

    /** 活动标题 */
    private String title;

    /** 活动描述 */
    private String description;

    /** 活动封面图 */
    private String coverImage;

    /** 团长ID */
    private Long leaderId;

    /** 团长姓名 */
    private String leaderName;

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

    /** 活动总销售额 */
    private BigDecimal totalAmount;

    /** 创建时间 */
    private LocalDateTime createTime;

    /**
     * 从实体转换为响应DTO
     * @param activity 活动实体
     * @return 活动响应DTO
     */
    public static ActivityResponse fromEntity(GroupActivity activity) {
        if (activity == null) {
            return null;
        }
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setTitle(activity.getTitle());
        response.setDescription(activity.getDescription());
        response.setCoverImage(activity.getCoverImage());
        response.setLeaderId(activity.getLeaderId());
        response.setStartTime(activity.getStartTime());
        response.setEndTime(activity.getEndTime());
        response.setMinGroupSize(activity.getMinGroupSize());
        response.setCurrentSize(activity.getCurrentSize());
        response.setStatus(activity.getStatus());
        response.setStatusDesc(getStatusDesc(activity.getStatus()));
        response.setDeliveryAddress(activity.getDeliveryAddress());
        response.setDeliveryTime(activity.getDeliveryTime());
        response.setTotalAmount(activity.getTotalAmount());
        response.setCreateTime(activity.getCreateTime());
        return response;
    }

    /**
     * 获取状态描述
     * @param status 状态码
     * @return 状态描述
     */
    private static String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "未开始";
            case 1: return "进行中";
            case 2: return "已结束";
            default: return "未知";
        }
    }
}
