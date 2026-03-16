package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.LeaderApplyRequest;
import com.groupbuy.dto.response.LeaderResponse;
import com.groupbuy.dto.response.LeaderStatsResponse;
import com.groupbuy.entity.Leader;
import com.groupbuy.entity.User;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.LeaderMapper;
import com.groupbuy.mapper.UserMapper;
import com.groupbuy.service.LeaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 团长服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderServiceImpl extends ServiceImpl<LeaderMapper, Leader> implements LeaderService {

    private final LeaderMapper leaderMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaderResponse applyLeader(LeaderApplyRequest request) {
        log.info("团长申请: userId={}, name={}", request.getUserId(), request.getName());
        // 校验用户是否存在
        User user = userMapper.selectById(request.getUserId());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        // 校验用户是否已申请过
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Leader::getUserId, request.getUserId());
        Leader existing = this.getOne(wrapper);
        if (existing != null) {
            throw new BusinessException(400, "您已提交过团长申请");
        }
        // 构建团长实体
        Leader leader = new Leader();
        leader.setUserId(request.getUserId());
        leader.setName(request.getName());
        leader.setPhone(request.getPhone());
        leader.setCommunity(request.getCommunity());
        leader.setAddress(request.getAddress());
        leader.setIdCard(request.getIdCard());
        leader.setStatus(0); // 待审核
        leader.setCommissionRate(new BigDecimal("0.05")); // 默认5%佣金
        leader.setTotalCommission(BigDecimal.ZERO);
        leader.setAvailableCommission(BigDecimal.ZERO);
        leader.setTotalSales(BigDecimal.ZERO);
        leader.setTotalOrders(0);
        leader.setDeleted(0);
        // 保存团长申请
        this.save(leader);
        log.info("团长申请提交成功: leaderId={}", leader.getId());
        return LeaderResponse.fromEntity(leader);
    }

    @Override
    public LeaderResponse getLeaderDetail(Long id) {
        log.info("查询团长详情: leaderId={}", id);
        if (id == null) {
            throw new BusinessException(400, "团长ID不能为空");
        }
        Leader leader = this.getById(id);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        return LeaderResponse.fromEntity(leader);
    }

    @Override
    public LeaderResponse getLeaderByUserId(Long userId) {
        log.info("根据用户ID查询团长: userId={}", userId);
        if (userId == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Leader::getUserId, userId);
        Leader leader = this.getOne(wrapper);
        if (leader == null) {
            throw new BusinessException(404, "您还不是团长");
        }
        return LeaderResponse.fromEntity(leader);
    }

    @Override
    public IPage<LeaderResponse> listLeaders(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        log.info("分页查询团长: pageNum={}, pageSize={}, status={}", pageNum, pageSize, status);
        Page<Leader> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Leader::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Leader::getName, keyword)
                    .or().like(Leader::getPhone, keyword)
                    .or().like(Leader::getCommunity, keyword));
        }
        wrapper.orderByDesc(Leader::getCreateTime);
        IPage<Leader> leaderPage = this.page(page, wrapper);
        return leaderPage.convert(LeaderResponse::fromEntity);
    }

    @Override
    public List<LeaderResponse> getPendingLeaders() {
        log.info("查询待审核团长");
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Leader::getStatus, 0)
               .orderByAsc(Leader::getCreateTime);
        List<Leader> leaders = this.list(wrapper);
        return leaders.stream()
                .map(LeaderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditLeader(Long id, boolean approved, String remark) {
        log.info("审核团长: leaderId={}, approved={}", id, approved);
        Leader leader = this.getById(id);
        if (leader == null) {
            throw new BusinessException(404, "团长申请不存在");
        }
        if (leader.getStatus() != 0) {
            throw new BusinessException(400, "该申请已审核过");
        }
        // 更新审核状态
        leader.setStatus(approved ? 1 : 2);
        leader.setAuditRemark(remark);
        leader.setAuditTime(LocalDateTime.now());
        this.updateById(leader);
        // 如通过，更新用户角色为团长
        if (approved) {
            User user = userMapper.selectById(leader.getUserId());
            if (user != null) {
                user.setRole("LEADER");
                userMapper.updateById(user);
            }
        }
        log.info("团长审核完成: leaderId={}, approved={}", id, approved);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaderResponse updateLeader(Long id, LeaderApplyRequest request) {
        log.info("更新团长信息: leaderId={}", id);
        Leader leader = this.getById(id);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        // 更新团长信息
        leader.setName(request.getName());
        leader.setPhone(request.getPhone());
        leader.setCommunity(request.getCommunity());
        leader.setAddress(request.getAddress());
        if (StringUtils.hasText(request.getIdCard())) {
            leader.setIdCard(request.getIdCard());
        }
        this.updateById(leader);
        log.info("团长信息更新成功: leaderId={}", id);
        return LeaderResponse.fromEntity(leader);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableLeader(Long id) {
        log.info("禁用团长: leaderId={}", id);
        Leader leader = this.getById(id);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        leader.setStatus(2); // 设为已拒绝/禁用状态
        this.updateById(leader);
        // 更新用户角色
        User user = userMapper.selectById(leader.getUserId());
        if (user != null) {
            user.setRole("USER");
            userMapper.updateById(user);
        }
        log.info("团长禁用成功: leaderId={}", id);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableLeader(Long id) {
        log.info("启用团长: leaderId={}", id);
        Leader leader = this.getById(id);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        leader.setStatus(1); // 设为已通过状态
        this.updateById(leader);
        // 更新用户角色
        User user = userMapper.selectById(leader.getUserId());
        if (user != null) {
            user.setRole("LEADER");
            userMapper.updateById(user);
        }
        log.info("团长启用成功: leaderId={}", id);
        return true;
    }

    @Override
    public LeaderStatsResponse getLeaderStats(Long leaderId) {
        log.info("查询团长统计数据: leaderId={}", leaderId);
        Leader leader = this.getById(leaderId);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        LeaderStatsResponse stats = new LeaderStatsResponse();
        stats.setLeaderId(leader.getId());
        stats.setLeaderName(leader.getName());
        stats.setTotalSales(leader.getTotalSales());
        stats.setMonthlySales(BigDecimal.ZERO); // 简化实现
        stats.setTotalOrders(leader.getTotalOrders());
        stats.setMonthlyOrders(0); // 简化实现
        stats.setTotalActivities(0); // 简化实现
        stats.setOngoingActivities(0); // 简化实现
        stats.setTotalCommission(leader.getTotalCommission());
        stats.setAvailableCommission(leader.getAvailableCommission());
        stats.setWithdrawnCommission(leader.getTotalCommission().subtract(leader.getAvailableCommission()));
        stats.setCommissionRate(leader.getCommissionRate());
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyWithdraw(Long leaderId, BigDecimal amount) {
        log.info("团长提现申请: leaderId={}, amount={}", leaderId, amount);
        Leader leader = this.getById(leaderId);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        if (leader.getAvailableCommission().compareTo(amount) < 0) {
            throw new BusinessException(400, "可提现金额不足");
        }
        // 简化实现：直接扣减可提现金额
        leader.setAvailableCommission(leader.getAvailableCommission().subtract(amount));
        this.updateById(leader);
        log.info("提现申请成功: leaderId={}, amount={}", leaderId, amount);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean processWithdraw(Long withdrawId, boolean approved) {
        log.info("处理提现申请: withdrawId={}, approved={}", withdrawId, approved);
        // 简化实现：不实现复杂提现流程
        throw new BusinessException(400, "暂不支持提现功能");
    }

    @Override
    public List<LeaderResponse> getLeadersByCommunity(String community) {
        log.info("根据社区查询团长: community={}", community);
        if (!StringUtils.hasText(community)) {
            throw new BusinessException(400, "社区名称不能为空");
        }
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Leader::getCommunity, community)
               .eq(Leader::getStatus, 1) // 只查询已通过的团长
               .orderByDesc(Leader::getTotalSales);
        List<Leader> leaders = this.list(wrapper);
        return leaders.stream()
                .map(LeaderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeaderResponse> getLeaderRanking(Integer limit) {
        log.info("查询团长排行榜: limit={}", limit);
        LambdaQueryWrapper<Leader> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Leader::getStatus, 1) // 只查询已通过的团长
               .orderByDesc(Leader::getTotalSales)
               .last("LIMIT " + (limit != null ? limit : 10));
        List<Leader> leaders = this.list(wrapper);
        return leaders.stream()
                .map(LeaderResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setCommissionRate(Long leaderId, BigDecimal rate) {
        log.info("设置团长佣金比例: leaderId={}, rate={}", leaderId, rate);
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new BusinessException(400, "佣金比例必须在0-1之间");
        }
        Leader leader = this.getById(leaderId);
        if (leader == null) {
            throw new BusinessException(404, "团长不存在");
        }
        leader.setCommissionRate(rate);
        boolean result = this.updateById(leader);
        log.info("佣金比例设置成功: leaderId={}, rate={}", leaderId, rate);
        return result;
    }
}
