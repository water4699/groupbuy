package com.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@TableName("t_operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 操作用户ID */
    private Long userId;
    /** 操作用户名 */
    private String username;
    /** 操作模块 */
    private String module;
    /** 操作类型: CREATE/UPDATE/DELETE/LOGIN/AUDIT 等 */
    private String action;
    /** 操作描述 */
    private String description;
    /** 请求路径 */
    private String requestUrl;
    /** 请求方法 */
    private String requestMethod;
    /** IP地址 */
    private String ip;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
