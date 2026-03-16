package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.groupbuy.entity.Leader;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 团长数据访问接口
 */
@Mapper
public interface LeaderMapper extends BaseMapper<Leader> {

    /**
     * 根据用户ID查询团长信息
     * @param userId 用户ID
     * @return 团长实体
     */
    @Select("SELECT * FROM t_leader WHERE user_id = #{userId} AND deleted = 0")
    Leader selectByUserId(@Param("userId") Long userId);

    /**
     * 分页查询团长列表
     * @param page 分页参数
     * @param status 审核状态（可选）
     * @param keyword 关键词搜索（可选）
     * @return 分页结果
     */
    IPage<Leader> selectLeaderPage(Page<Leader> page,
                                   @Param("status") Integer status,
                                   @Param("keyword") String keyword);

    /**
     * 查询待审核的团长申请
     * @return 待审核团长列表
     */
    @Select("SELECT * FROM t_leader WHERE status = 0 AND deleted = 0 ORDER BY create_time DESC")
    List<Leader> selectPendingLeaders();

    /**
     * 根据社区名称查询团长
     * @param community 社区名称
     * @return 团长列表
     */
    @Select("SELECT * FROM t_leader WHERE community = #{community} AND deleted = 0")
    List<Leader> selectByCommunity(@Param("community") String community);

    /**
     * 更新团长佣金
     * @param leaderId 团长ID
     * @param commission 佣金金额
     * @return 影响行数
     */
    @Update("UPDATE t_leader SET total_commission = total_commission + #{commission}, available_commission = available_commission + #{commission} WHERE id = #{leaderId}")
    int addCommission(@Param("leaderId") Long leaderId, @Param("commission") BigDecimal commission);

    /**
     * 扣减可提现佣金（提现时调用）
     * @param leaderId 团长ID
     * @param amount 提现金额
     * @return 影响行数
     */
    @Update("UPDATE t_leader SET available_commission = available_commission - #{amount} WHERE id = #{leaderId} AND available_commission >= #{amount}")
    int deductAvailableCommission(@Param("leaderId") Long leaderId, @Param("amount") BigDecimal amount);

    /**
     * 更新团长销售统计
     * @param leaderId 团长ID
     * @param salesAmount 销售额
     * @param orderCount 订单数
     * @return 影响行数
     */
    @Update("UPDATE t_leader SET total_sales = total_sales + #{salesAmount}, total_orders = total_orders + #{orderCount} WHERE id = #{leaderId}")
    int updateSalesStats(@Param("leaderId") Long leaderId,
                         @Param("salesAmount") BigDecimal salesAmount,
                         @Param("orderCount") Integer orderCount);

    /**
     * 查询销售额排名前N的团长
     * @param limit 数量限制
     * @return 团长列表
     */
    @Select("SELECT * FROM t_leader WHERE status = 1 AND deleted = 0 ORDER BY total_sales DESC LIMIT #{limit}")
    List<Leader> selectTopLeaders(@Param("limit") Integer limit);
}
