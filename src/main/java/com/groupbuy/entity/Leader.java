package com.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团长实体类
 * 对应数据库表：t_leader
 */
@Data
@TableName("t_leader")
public class Leader {

    /** 团长ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 团长姓名 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 所属社区/小区名称 */
    private String community;

    /** 详细地址（自提点地址） */
    private String address;

    /** 身份证号 */
    private String idCard;

    /** 审核状态：0-待审核, 1-已通过, 2-已拒绝 */
    private Integer status;

    /** 审核备注 */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 佣金比例（如0.05表示5%） */
    private BigDecimal commissionRate;

    /** 累计佣金 */
    private BigDecimal totalCommission;

    /** 可提现佣金 */
    private BigDecimal availableCommission;

    /** 累计销售额 */
    private BigDecimal totalSales;

    /** 累计订单数 */
    private Integer totalOrders;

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
