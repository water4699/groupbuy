package com.groupbuy.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 管理后台仪表盘响应DTO
 */
@Data
public class DashboardResponse {

    // ===== 核心 KPI =====
    /** 总用户数 */
    private Long totalUsers;
    /** 总订单数 */
    private Long totalOrders;
    /** 总销售额 */
    private BigDecimal totalSales;
    /** 总商品数 */
    private Long totalProducts;
    /** 团长数量 */
    private Long totalLeaders;
    /** 活动数量 */
    private Long totalActivities;

    // ===== 今日数据 =====
    /** 今日新增用户 */
    private Long todayNewUsers;
    /** 今日订单数 */
    private Long todayOrders;
    /** 今日销售额 */
    private BigDecimal todaySales;

    // ===== 订单状态分布 =====
    /** 各状态订单数 {0:待支付, 1:已支付, 2:配送中, 3:已完成, 4:已取消, 5:已退款} */
    private Map<String, Long> orderStatusDistribution;

    // ===== 趋势数据（近7天） =====
    /** 每日销售额趋势 [{date: "2026-03-10", amount: 1500.00}] */
    private List<Map<String, Object>> dailySalesTrend;

    /** 每日订单量趋势 [{date: "2026-03-10", count: 25}] */
    private List<Map<String, Object>> dailyOrdersTrend;

    // ===== 排行榜 =====
    /** 热销商品Top5 [{productName, sales}] */
    private List<Map<String, Object>> topProducts;

    /** 团长销售排行Top5 [{leaderName, totalSales}] */
    private List<Map<String, Object>> topLeaders;
}
