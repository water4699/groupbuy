package com.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团购活动实体类
 * 对应数据库表：t_group_activity
 */
@Data
@TableName("t_group_activity")
public class GroupActivity {

    /** 活动ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动标题 */
    private String title;

    /** 活动描述 */
    private String description;

    /** 活动封面图 */
    private String coverImage;

    /** 团长ID */
    private Long leaderId;

    /** 活动开始时间 */
    private LocalDateTime startTime;

    /** 活动结束时间 */
    private LocalDateTime endTime;

    /** 最低成团人数 */
    private Integer minGroupSize;

    /** 当前参团人数 */
    private Integer currentSize;

    /** 活动状态：0-未开始, 1-进行中, 2-已成团, 3-已结束, 4-已取消 */
    private Integer status;

    /** 配送地址/自提点 */
    private String deliveryAddress;

    /** 预计配送时间 */
    private LocalDateTime deliveryTime;

    /** 活动总销售额 */
    private BigDecimal totalAmount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标记 */
    @TableLogic
    private Integer deleted;
}
