package com.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.LeaderApplyRequest;
import com.groupbuy.dto.response.LeaderResponse;
import com.groupbuy.dto.response.LeaderStatsResponse;
import com.groupbuy.entity.Leader;

import java.math.BigDecimal;
import java.util.List;

/**
 * 团长服务接口
 */
public interface LeaderService extends IService<Leader> {

    /**
     * 申请成为团长
     * @param request 团长申请信息
     * @return 申请结果
     */
    LeaderResponse applyLeader(LeaderApplyRequest request);

    /**
     * 获取团长详情
     * @param id 团长ID
     * @return 团长详情
     */
    LeaderResponse getLeaderDetail(Long id);

    /**
     * 根据用户ID获取团长信息
     * @param userId 用户ID
     * @return 团长信息
     */
    LeaderResponse getLeaderByUserId(Long userId);

    /**
     * 分页查询团长列表（管理员）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param status 审核状态（可选）
     * @param keyword 关键词（可选）
     * @return 分页团长列表
     */
    IPage<LeaderResponse> listLeaders(Integer pageNum, Integer pageSize, Integer status, String keyword);

    /**
     * 获取待审核的团长申请列表
     * @return 待审核团长列表
     */
    List<LeaderResponse> getPendingLeaders();

    /**
     * 审核团长申请
     * @param id 团长ID
     * @param approved 是否通过
     * @param remark 审核备注
     * @return 是否操作成功
     */
    boolean auditLeader(Long id, boolean approved, String remark);

    /**
     * 更新团长信息
     * @param id 团长ID
     * @param request 更新信息
     * @return 更新后的团长信息
     */
    LeaderResponse updateLeader(Long id, LeaderApplyRequest request);

    /**
     * 禁用团长
     * @param id 团长ID
     * @return 是否操作成功
     */
    boolean disableLeader(Long id);

    /**
     * 启用团长
     * @param id 团长ID
     * @return 是否操作成功
     */
    boolean enableLeader(Long id);

    /**
     * 获取团长统计数据
     * @param leaderId 团长ID
     * @return 统计数据
     */
    LeaderStatsResponse getLeaderStats(Long leaderId);

    /**
     * 团长提现申请
     * @param leaderId 团长ID
     * @param amount 提现金额
     * @return 是否申请成功
     */
    boolean applyWithdraw(Long leaderId, BigDecimal amount);

    /**
     * 处理提现申请（管理员）
     * @param withdrawId 提现申请ID
     * @param approved 是否同意
     * @return 是否处理成功
     */
    boolean processWithdraw(Long withdrawId, boolean approved);

    /**
     * 根据社区查询团长
     * @param community 社区名称
     * @return 团长列表
     */
    List<LeaderResponse> getLeadersByCommunity(String community);

    /**
     * 获取销售排行榜
     * @param limit 数量限制
     * @return 团长排行列表
     */
    List<LeaderResponse> getLeaderRanking(Integer limit);

    /**
     * 设置团长佣金比例
     * @param leaderId 团长ID
     * @param rate 佣金比例
     * @return 是否设置成功
     */
    boolean setCommissionRate(Long leaderId, BigDecimal rate);
}
