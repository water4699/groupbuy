package com.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 站内消息实体
 */
@Data
@TableName("t_message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    /** 消息类型: ORDER-订单通知, SYSTEM-系统消息, ACTIVITY-活动通知 */
    private String type;
    /** 是否已读: 0-未读, 1-已读 */
    private Integer readStatus;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
