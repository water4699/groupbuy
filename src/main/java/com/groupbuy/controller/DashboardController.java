package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.groupbuy.common.Result;
import com.groupbuy.dto.response.DashboardResponse;
import com.groupbuy.entity.*;
import com.groupbuy.mapper.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理后台仪表盘控制器
 * 提供系统运营数据概览
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@Tag(name = "管理后台仪表盘", description = "运营数据概览")
public class DashboardController {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final LeaderMapper leaderMapper;
    private final GroupActivityMapper activityMapper;
    private final OrderItemMapper orderItemMapper;

    @GetMapping
    @Operation(summary = "获取仪表盘数据", description = "返回系统核心KPI、趋势图表、排行榜等数据")
    public Result<DashboardResponse> getDashboard() {
        log.info("获取仪表盘数据");
        DashboardResponse resp = new DashboardResponse();
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();

        // ===== 核心 KPI =====
        resp.setTotalUsers(userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getStatus, 1)));
        resp.setTotalOrders(orderMapper.selectCount(null));
        resp.setTotalProducts(productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
        resp.setTotalLeaders(leaderMapper.selectCount(new LambdaQueryWrapper<Leader>().eq(Leader::getStatus, 1)));
        resp.setTotalActivities(activityMapper.selectCount(null));

        // 总销售额（已支付+配送中+已完成的订单）
        LambdaQueryWrapper<Order> salesWrapper = new LambdaQueryWrapper<>();
        salesWrapper.in(Order::getStatus, 1, 2, 3);
        List<Order> paidOrders = orderMapper.selectList(salesWrapper);
        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        resp.setTotalSales(totalSales);

        // ===== 今日数据 =====
        resp.setTodayNewUsers(userMapper.selectCount(
                new LambdaQueryWrapper<User>().ge(User::getCreateTime, todayStart)));
        LambdaQueryWrapper<Order> todayOrderWrapper = new LambdaQueryWrapper<>();
        todayOrderWrapper.ge(Order::getCreateTime, todayStart);
        resp.setTodayOrders(orderMapper.selectCount(todayOrderWrapper));

        LambdaQueryWrapper<Order> todaySalesWrapper = new LambdaQueryWrapper<>();
        todaySalesWrapper.ge(Order::getCreateTime, todayStart).in(Order::getStatus, 1, 2, 3);
        List<Order> todayPaidOrders = orderMapper.selectList(todaySalesWrapper);
        BigDecimal todaySales = todayPaidOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        resp.setTodaySales(todaySales);

        // ===== 订单状态分布 =====
        Map<String, Long> statusDist = new LinkedHashMap<>();
        String[] statusNames = {"待支付", "已支付", "配送中", "已完成", "已取消", "已退款"};
        for (int i = 0; i <= 5; i++) {
            long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, i));
            statusDist.put(statusNames[i], count);
        }
        resp.setOrderStatusDistribution(statusDist);

        // ===== 近7天趋势 =====
        List<Map<String, Object>> dailySalesTrend = new ArrayList<>();
        List<Map<String, Object>> dailyOrdersTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = dayStart.plusDays(1);

            LambdaQueryWrapper<Order> dayWrapper = new LambdaQueryWrapper<>();
            dayWrapper.ge(Order::getCreateTime, dayStart).lt(Order::getCreateTime, dayEnd)
                      .in(Order::getStatus, 1, 2, 3);
            List<Order> dayOrders = orderMapper.selectList(dayWrapper);
            BigDecimal daySales = dayOrders.stream()
                    .map(Order::getPayAmount).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long dayCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, dayStart).lt(Order::getCreateTime, dayEnd));

            Map<String, Object> salesPoint = new LinkedHashMap<>();
            salesPoint.put("date", date.toString());
            salesPoint.put("amount", daySales);
            dailySalesTrend.add(salesPoint);

            Map<String, Object> orderPoint = new LinkedHashMap<>();
            orderPoint.put("date", date.toString());
            orderPoint.put("count", dayCount);
            dailyOrdersTrend.add(orderPoint);
        }
        resp.setDailySalesTrend(dailySalesTrend);
        resp.setDailyOrdersTrend(dailyOrdersTrend);

        // ===== 热销商品Top5 =====
        List<Product> hotProducts = productMapper.selectHotProducts(5);
        List<Map<String, Object>> topProducts = hotProducts.stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productName", p.getName());
            m.put("sales", p.getSales());
            m.put("groupPrice", p.getGroupPrice());
            return m;
        }).collect(Collectors.toList());
        resp.setTopProducts(topProducts);

        // ===== 团长排行Top5 =====
        List<Leader> topLeaderList = leaderMapper.selectTopLeaders(5);
        List<Map<String, Object>> topLeaders = topLeaderList.stream().map(l -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("leaderName", l.getName());
            m.put("totalSales", l.getTotalSales());
            m.put("totalOrders", l.getTotalOrders());
            return m;
        }).collect(Collectors.toList());
        resp.setTopLeaders(topLeaders);

        return Result.success(resp);
    }
}
