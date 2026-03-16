package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.groupbuy.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 订单数据访问接口
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 根据订单编号查询订单
     * @param orderNo 订单编号
     * @return 订单实体
     */
    @Select("SELECT * FROM t_order WHERE order_no = #{orderNo} AND deleted = 0")
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 分页查询用户订单
     * @param page 分页参数
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM t_order WHERE user_id = #{userId} AND deleted = 0" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<Order> selectUserOrders(Page<Order> page,
                                  @Param("userId") Long userId,
                                  @Param("status") Integer status);

    /**
     * 分页查询团长订单（团长管理的活动产生的订单）
     * @param page 分页参数
     * @param leaderId 团长ID
     * @param status 订单状态（可选）
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM t_order WHERE leader_id = #{leaderId} AND deleted = 0" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<Order> selectLeaderOrders(Page<Order> page,
                                    @Param("leaderId") Long leaderId,
                                    @Param("status") Integer status);

    /**
     * 分页查询所有订单（管理员）
     * @param page 分页参数
     * @param status 订单状态（可选）
     * @param keyword 关键词（可选）
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM t_order WHERE deleted = 0" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (order_no LIKE CONCAT('%',#{keyword},'%') OR receiver_name LIKE CONCAT('%',#{keyword},'%'))</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<Order> selectAllOrders(Page<Order> page,
                                 @Param("status") Integer status,
                                 @Param("keyword") String keyword);

    /**
     * 查询活动的订单列表
     * @param activityId 活动ID
     * @return 订单列表
     */
    @Select("SELECT * FROM t_order WHERE activity_id = #{activityId} AND deleted = 0 ORDER BY create_time DESC")
    List<Order> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 统计指定日期范围内的销售额
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 销售额
     */
    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM t_order WHERE deleted = 0 AND status IN (1,2,3) AND DATE(create_time) BETWEEN #{startDate} AND #{endDate}")
    BigDecimal sumSalesAmount(@Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    /**
     * 统计指定日期范围内的订单数量
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 订单数量
     */
    @Select("SELECT COUNT(1) FROM t_order WHERE deleted = 0 AND DATE(create_time) BETWEEN #{startDate} AND #{endDate}")
    Integer countOrders(@Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

    /**
     * 按日期统计销售数据（用于图表）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日期-销售额映射
     */
    @Select("SELECT DATE(create_time) AS date, COALESCE(SUM(pay_amount), 0) AS amount, COUNT(1) AS count FROM t_order WHERE deleted = 0 AND status IN (1,2,3) AND DATE(create_time) BETWEEN #{startDate} AND #{endDate} GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> selectDailySalesStats(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    /**
     * 查询超时未支付的订单（用于自动取消）
     * @param minutes 超时分钟数
     * @return 超时订单列表
     */
    @Select("SELECT * FROM t_order WHERE status = 0 AND deleted = 0 AND TIMESTAMPDIFF(MINUTE, create_time, NOW()) > #{minutes}")
    List<Order> selectTimeoutUnpaidOrders(@Param("minutes") Integer minutes);
}
