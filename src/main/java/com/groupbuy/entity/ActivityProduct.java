package com.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动商品关联实体类
 * 对应数据库表：t_activity_product
 */
@Data
@TableName("t_activity_product")
public class ActivityProduct {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 商品ID */
    private Long productId;

    /** 活动价格（可覆盖商品团购价） */
    private BigDecimal activityPrice;

    /** 活动库存限制 */
    private Integer activityStock;

    /** 已售数量 */
    private Integer soldQuantity;

    /** 限购数量（0表示不限购） */
    private Integer limitQuantity;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
