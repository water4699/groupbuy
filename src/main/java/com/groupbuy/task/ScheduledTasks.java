package com.groupbuy.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.groupbuy.entity.GroupActivity;
import com.groupbuy.service.GroupActivityService;
import com.groupbuy.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统定时任务
 * 1. 自动取消超时未支付订单（每5分钟执行）
 * 2. 自动更新活动状态（每分钟执行）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final OrderService orderService;
    private final GroupActivityService activityService;

    /**
     * 自动取消超时未支付订单
     * 每5分钟执行一次，取消创建超过30分钟未支付的订单
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void autoCancelTimeoutOrders() {
        log.debug("执行定时任务: 自动取消超时未支付订单");
        try {
            orderService.autoCancelTimeoutOrders(30);
        } catch (Exception e) {
            log.error("自动取消超时订单异常", e);
        }
    }

    /**
     * 自动更新活动状态
     * 每分钟执行一次：
     * - 到达开始时间的活动：未开始(0) → 进行中(1)
     * - 到达结束时间的活动：进行中(1) → 已结束(2)
     */
    @Scheduled(fixedRate = 60 * 1000)
    public void autoUpdateActivityStatus() {
        log.debug("执行定时任务: 自动更新活动状态");
        try {
            LocalDateTime now = LocalDateTime.now();

            // 1. 未开始 → 进行中（已到达开始时间）
            LambdaQueryWrapper<GroupActivity> startWrapper = new LambdaQueryWrapper<>();
            startWrapper.eq(GroupActivity::getStatus, 0)
                        .le(GroupActivity::getStartTime, now);
            List<GroupActivity> toStart = activityService.list(startWrapper);
            for (GroupActivity activity : toStart) {
                activity.setStatus(1); // 进行中
                activityService.updateById(activity);
                log.info("活动自动启动: id={}, title={}", activity.getId(), activity.getTitle());
            }

            // 2. 进行中 → 已结束（已到达结束时间）
            LambdaQueryWrapper<GroupActivity> endWrapper = new LambdaQueryWrapper<>();
            endWrapper.eq(GroupActivity::getStatus, 1)
                      .le(GroupActivity::getEndTime, now);
            List<GroupActivity> toEnd = activityService.list(endWrapper);
            for (GroupActivity activity : toEnd) {
                activity.setStatus(2); // 已结束
                activityService.updateById(activity);
                log.info("活动自动结束: id={}, title={}", activity.getId(), activity.getTitle());
            }
        } catch (Exception e) {
            log.error("自动更新活动状态异常", e);
        }
    }
}
