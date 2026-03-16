package com.groupbuy.dto.response;

import com.groupbuy.entity.Leader;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团长响应DTO
 */
@Data
public class LeaderResponse {

    /** 团长ID */
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 团长姓名 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 所属社区 */
    private String community;

    /** 详细地址 */
    private String address;

    /** 审核状态 */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 审核备注 */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 佣金比例 */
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
    private LocalDateTime createTime;

    /**
     * 从实体转换为响应DTO
     * @param leader 团长实体
     * @return 团长响应DTO
     */
    public static LeaderResponse fromEntity(Leader leader) {
        if (leader == null) {
            return null;
        }
        LeaderResponse response = new LeaderResponse();
        response.setId(leader.getId());
        response.setUserId(leader.getUserId());
        response.setName(leader.getName());
        response.setPhone(leader.getPhone());
        response.setCommunity(leader.getCommunity());
        response.setAddress(leader.getAddress());
        response.setStatus(leader.getStatus());
        response.setStatusDesc(getStatusDesc(leader.getStatus()));
        response.setAuditRemark(leader.getAuditRemark());
        response.setAuditTime(leader.getAuditTime());
        response.setCommissionRate(leader.getCommissionRate());
        response.setTotalCommission(leader.getTotalCommission());
        response.setAvailableCommission(leader.getAvailableCommission());
        response.setTotalSales(leader.getTotalSales());
        response.setTotalOrders(leader.getTotalOrders());
        response.setCreateTime(leader.getCreateTime());
        return response;
    }

    /**
     * 获取状态描述
     * @param status 状态码
     * @return 状态描述
     */
    public static String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "未知";
        }
    }
}
