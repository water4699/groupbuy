package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.groupbuy.entity.GroupActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 团购活动数据访问接口
 */
@Mapper
public interface GroupActivityMapper extends BaseMapper<GroupActivity> {

    /**
     * 分页查询活动列表（支持多条件筛选）
     * @param page 分页参数
     * @param leaderId 团长ID（可选）
     * @param status 活动状态（可选）
     * @param keyword 关键词搜索（可选）
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM t_group_activity WHERE deleted = 0" +
            "<if test='leaderId != null'> AND leader_id = #{leaderId}</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (title LIKE CONCAT('%',#{keyword},'%') OR description LIKE CONCAT('%',#{keyword},'%'))</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<GroupActivity> selectActivityPage(Page<GroupActivity> page,
                                            @Param("leaderId") Long leaderId,
                                            @Param("status") Integer status,
                                            @Param("keyword") String keyword);

    /**
     * 查询进行中的活动列表
     * @return 活动列表
     */
    @Select("SELECT * FROM t_group_activity WHERE status = 1 AND deleted = 0 ORDER BY create_time DESC")
    List<GroupActivity> selectOngoingActivities();

    /**
     * 查询团长的活动列表
     * @param leaderId 团长ID
     * @return 活动列表
     */
    @Select("SELECT * FROM t_group_activity WHERE leader_id = #{leaderId} AND deleted = 0 ORDER BY create_time DESC")
    List<GroupActivity> selectByLeaderId(@Param("leaderId") Long leaderId);

    /**
     * 更新活动参团人数
     * @param activityId 活动ID
     * @param increment 增量（可为负数）
     * @return 影响行数
     */
    @Update("UPDATE t_group_activity SET current_size = current_size + #{increment} WHERE id = #{activityId} AND deleted = 0")
    int updateCurrentSize(@Param("activityId") Long activityId, @Param("increment") Integer increment);

    /**
     * 查询即将结束的活动（用于定时任务）
     * @param hours 小时数
     * @return 活动列表
     */
    @Select("SELECT * FROM t_group_activity WHERE status = 1 AND deleted = 0 AND end_time BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL #{hours} HOUR)")
    List<GroupActivity> selectEndingSoon(@Param("hours") Integer hours);

    /**
     * 统计团长的活动数量
     * @param leaderId 团长ID
     * @param status 状态（可选）
     * @return 活动数量
     */
    @Select("<script>" +
            "SELECT COUNT(1) FROM t_group_activity WHERE leader_id = #{leaderId} AND deleted = 0" +
            "<if test='status != null'> AND status = #{status}</if>" +
            "</script>")
    Integer countByLeader(@Param("leaderId") Long leaderId, @Param("status") Integer status);
}
