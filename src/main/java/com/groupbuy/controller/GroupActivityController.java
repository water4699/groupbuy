package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.groupbuy.common.Result;
import com.groupbuy.dto.request.ActivityRequest;
import com.groupbuy.dto.response.ActivityDetailResponse;
import com.groupbuy.dto.response.ActivityResponse;
import com.groupbuy.service.GroupActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 团购活动控制器
 * 提供团购活动的创建、管理、查询等接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GroupActivityController {

    private final GroupActivityService activityService;

    /**
     * 创建团购活动（团长/管理员）
     * POST /api/activities
     */
    @PostMapping("/activities")
    public Result<ActivityResponse> createActivity(@Valid @RequestBody ActivityRequest request) {
        log.info("创建团购活动请求: title={}", request.getTitle());
        ActivityResponse response = activityService.createActivity(request);
        return Result.success("活动创建成功", response);
    }

    /**
     * 更新活动信息（团长/管理员）
     * PUT /api/activities/{id}
     */
    @PutMapping("/activities/{id}")
    public Result<ActivityResponse> updateActivity(@PathVariable Long id,
                                                   @Valid @RequestBody ActivityRequest request) {
        log.info("更新团购活动请求: activityId={}", id);
        ActivityResponse response = activityService.updateActivity(id, request);
        return Result.success("活动更新成功", response);
    }

    /**
     * 取消活动（团长/管理员）
     * PUT /api/activities/{id}/cancel
     */
    @PutMapping("/activities/{id}/cancel")
    public Result<Void> cancelActivity(@PathVariable Long id) {
        log.info("取消团购活动请求: activityId={}", id);
        activityService.cancelActivity(id);
        return Result.success("活动取消成功", null);
    }

    /**
     * 开始活动（团长/管理员）
     * PUT /api/activities/{id}/start
     */
    @PutMapping("/activities/{id}/start")
    public Result<Void> startActivity(@PathVariable Long id) {
        log.info("启动团购活动请求: activityId={}", id);
        activityService.startActivity(id);
        return Result.success("活动启动成功", null);
    }

    /**
     * 结束活动（团长/管理员）
     * PUT /api/activities/{id}/end
     */
    @PutMapping("/activities/{id}/end")
    public Result<Void> endActivity(@PathVariable Long id) {
        log.info("结束团购活动请求: activityId={}", id);
        activityService.endActivity(id);
        return Result.success("活动结束成功", null);
    }

    /**
     * 获取活动详情（公开）
     * GET /api/activities/{id}
     */
    @GetMapping("/activities/{id}")
    public Result<ActivityDetailResponse> getActivityDetail(@PathVariable Long id) {
        log.info("查询活动详情: activityId={}", id);
        return Result.success(activityService.getActivityDetail(id));
    }

    /**
     * 分页查询活动列表（公开）
     * GET /api/activities
     */
    @GetMapping("/activities")
    public Result<IPage<ActivityResponse>> listActivities(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long leaderId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        log.info("分页查询活动: pageNum={}, pageSize={}", pageNum, pageSize);
        return Result.success(activityService.listActivities(pageNum, pageSize, leaderId, status, keyword));
    }

    /**
     * 获取进行中的活动（首页）
     * GET /api/activities/ongoing
     */
    @GetMapping("/activities/ongoing")
    public Result<List<ActivityResponse>> getOngoingActivities() {
        log.info("查询进行中的活动");
        return Result.success(activityService.getOngoingActivities());
    }

    /**
     * 获取团长的活动列表（团长）
     * GET /api/leader/activities
     */
    @GetMapping("/leader/activities")
    public Result<List<ActivityResponse>> getMyActivities(@RequestParam Long leaderId) {
        log.info("查询团长活动: leaderId={}", leaderId);
        return Result.success(activityService.getLeaderActivities(leaderId));
    }

    /**
     * 添加活动商品（团长/管理员）
     * POST /api/activities/{activityId}/products
     */
    @PostMapping("/activities/{activityId}/products")
    public Result<Void> addActivityProduct(@PathVariable Long activityId,
                                           @RequestParam Long productId,
                                           @RequestParam BigDecimal activityPrice,
                                           @RequestParam Integer activityStock) {
        log.info("添加活动商品: activityId={}, productId={}", activityId, productId);
        activityService.addActivityProduct(activityId, productId, activityPrice, activityStock);
        return Result.success("商品添加成功", null);
    }

    /**
     * 移除活动商品（团长/管理员）
     * DELETE /api/activities/{activityId}/products/{productId}
     */
    @DeleteMapping("/activities/{activityId}/products/{productId}")
    public Result<Void> removeActivityProduct(@PathVariable Long activityId,
                                              @PathVariable Long productId) {
        log.info("移除活动商品: activityId={}, productId={}", activityId, productId);
        activityService.removeActivityProduct(activityId, productId);
        return Result.success("商品移除成功", null);
    }
}
