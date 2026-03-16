package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.groupbuy.common.Result;
import com.groupbuy.dto.request.LeaderApplyRequest;
import com.groupbuy.dto.response.LeaderResponse;
import com.groupbuy.dto.response.LeaderStatsResponse;
import com.groupbuy.service.LeaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 团长管理控制器
 * 提供团长申请、审核、管理等接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LeaderController {

    private final LeaderService leaderService;

    /**
     * 申请成为团长（用户）
     * POST /api/leader/apply
     */
    @PostMapping("/leader/apply")
    public Result<LeaderResponse> applyLeader(@Valid @RequestBody LeaderApplyRequest request) {
        log.info("收到团长申请: userId={}, name={}", request.getUserId(), request.getName());
        LeaderResponse response = leaderService.applyLeader(request);
        return Result.success("申请提交成功", response);
    }

    /**
     * 获取我的团长信息（团长）
     * GET /api/leader/profile
     */
    @GetMapping("/leader/profile")
    public Result<LeaderResponse> getMyLeaderInfo(@RequestParam Long userId) {
        log.info("查询团长信息: userId={}", userId);
        return Result.success(leaderService.getLeaderByUserId(userId));
    }

    /**
     * 更新团长信息（团长）
     * PUT /api/leader/profile
     */
    @PutMapping("/leader/profile")
    public Result<LeaderResponse> updateLeaderInfo(@RequestParam Long leaderId,
                                                   @Valid @RequestBody LeaderApplyRequest request) {
        log.info("更新团长信息: leaderId={}", leaderId);
        LeaderResponse response = leaderService.updateLeader(leaderId, request);
        return Result.success("更新成功", response);
    }

    /**
     * 获取团长统计数据（团长）
     * GET /api/leader/stats
     */
    @GetMapping("/leader/stats")
    public Result<LeaderStatsResponse> getLeaderStats(@RequestParam Long leaderId) {
        log.info("查询团长统计: leaderId={}", leaderId);
        return Result.success(leaderService.getLeaderStats(leaderId));
    }

    /**
     * 团长提现申请（团长）
     * POST /api/leader/withdraw
     */
    @PostMapping("/leader/withdraw")
    public Result<Void> applyWithdraw(@RequestParam Long leaderId,
                                      @RequestParam BigDecimal amount) {
        log.info("团长提现申请: leaderId={}, amount={}", leaderId, amount);
        leaderService.applyWithdraw(leaderId, amount);
        return Result.success("提现申请已提交", null);
    }

    /**
     * 获取团长详情（公开）
     * GET /api/leaders/{id}
     */
    @GetMapping("/leaders/{id}")
    public Result<LeaderResponse> getLeaderDetail(@PathVariable Long id) {
        log.info("查询团长详情: leaderId={}", id);
        return Result.success(leaderService.getLeaderDetail(id));
    }

    /**
     * 根据社区查询团长（公开）
     * GET /api/leaders/community
     */
    @GetMapping("/leaders/community")
    public Result<List<LeaderResponse>> getLeadersByCommunity(@RequestParam String community) {
        log.info("根据社区查询团长: community={}", community);
        return Result.success(leaderService.getLeadersByCommunity(community));
    }

    /**
     * 获取团长排行榜（公开）
     * GET /api/leaders/ranking
     */
    @GetMapping("/leaders/ranking")
    public Result<List<LeaderResponse>> getLeaderRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("查询团长排行榜: limit={}", limit);
        return Result.success(leaderService.getLeaderRanking(limit));
    }

    /**
     * 分页查询团长列表（管理员）
     * GET /api/admin/leaders
     */
    @GetMapping("/admin/leaders")
    public Result<IPage<LeaderResponse>> listLeaders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        log.info("分页查询团长: pageNum={}, pageSize={}, status={}", pageNum, pageSize, status);
        return Result.success(leaderService.listLeaders(pageNum, pageSize, status, keyword));
    }

    /**
     * 获取待审核团长列表（管理员）
     * GET /api/admin/leaders/pending
     */
    @GetMapping("/admin/leaders/pending")
    public Result<List<LeaderResponse>> getPendingLeaders() {
        log.info("查询待审核团长列表");
        return Result.success(leaderService.getPendingLeaders());
    }

    /**
     * 审核团长申请（管理员）
     * PUT /api/admin/leaders/{id}/audit
     */
    @PutMapping("/admin/leaders/{id}/audit")
    public Result<Void> auditLeader(@PathVariable Long id,
                                    @RequestParam boolean approved,
                                    @RequestParam(required = false) String remark) {
        log.info("审核团长申请: leaderId={}, approved={}", id, approved);
        leaderService.auditLeader(id, approved, remark);
        return Result.success("审核完成", null);
    }

    /**
     * 禁用团长（管理员）
     * PUT /api/admin/leaders/{id}/disable
     */
    @PutMapping("/admin/leaders/{id}/disable")
    public Result<Void> disableLeader(@PathVariable Long id) {
        log.info("禁用团长: leaderId={}", id);
        leaderService.disableLeader(id);
        return Result.success("禁用成功", null);
    }

    /**
     * 启用团长（管理员）
     * PUT /api/admin/leaders/{id}/enable
     */
    @PutMapping("/admin/leaders/{id}/enable")
    public Result<Void> enableLeader(@PathVariable Long id) {
        log.info("启用团长: leaderId={}", id);
        leaderService.enableLeader(id);
        return Result.success("启用成功", null);
    }

    /**
     * 设置团长佣金比例（管理员）
     * PUT /api/admin/leaders/{id}/commission-rate
     */
    @PutMapping("/admin/leaders/{id}/commission-rate")
    public Result<Void> setCommissionRate(@PathVariable Long id,
                                          @RequestParam BigDecimal rate) {
        log.info("设置佣金比例: leaderId={}, rate={}", id, rate);
        leaderService.setCommissionRate(id, rate);
        return Result.success("设置成功", null);
    }

    /**
     * 处理提现申请（管理员）
     * PUT /api/admin/withdraws/{id}/process
     */
    @PutMapping("/admin/withdraws/{id}/process")
    public Result<Void> processWithdraw(@PathVariable Long id,
                                        @RequestParam boolean approved) {
        log.info("处理提现申请: withdrawId={}, approved={}", id, approved);
        leaderService.processWithdraw(id, approved);
        return Result.success("处理完成", null);
    }
}
