package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 团长统计数据响应DTO
 */
@Data
public class LeaderStatsResponse {

    /** 团长ID */
    private Long leaderId;

    /** 团长姓名 */
    private String leaderName;

    /** 累计销售额 */
    private BigDecimal totalSales;

    /** 本月销售额 */
    private BigDecimal monthlySales;

    /** 累计订单数 */
    private Integer totalOrders;

    /** 本月订单数 */
    private Integer monthlyOrders;

    /** 累计活动数 */
    private Integer totalActivities;

    /** 进行中活动数 */
    private Integer ongoingActivities;

    /** 累计佣金 */
    private BigDecimal totalCommission;

    /** 可提现佣金 */
    private BigDecimal availableCommission;

    /** 已提现佣金 */
    private BigDecimal withdrawnCommission;

    /** 佣金比例 */
    private BigDecimal commissionRate;
}
