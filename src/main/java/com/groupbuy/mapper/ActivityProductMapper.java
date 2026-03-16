package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.groupbuy.entity.ActivityProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

/**
 * 活动商品关联数据访问接口
 */
@Mapper
public interface ActivityProductMapper extends BaseMapper<ActivityProduct> {

    /**
     * 根据活动ID查询活动商品列表
     * @param activityId 活动ID
     * @return 活动商品列表
     */
    @Select("SELECT * FROM t_activity_product WHERE activity_id = #{activityId}")
    List<ActivityProduct> selectByActivityId(@Param("activityId") Long activityId);

    /**
     * 根据活动ID和商品ID查询
     * @param activityId 活动ID
     * @param productId 商品ID
     * @return 活动商品关联
     */
    @Select("SELECT * FROM t_activity_product WHERE activity_id = #{activityId} AND product_id = #{productId}")
    ActivityProduct selectByActivityAndProduct(@Param("activityId") Long activityId, 
                                               @Param("productId") Long productId);

    /**
     * 删除活动的所有商品关联
     * @param activityId 活动ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_activity_product WHERE activity_id = #{activityId}")
    int deleteByActivityId(@Param("activityId") Long activityId);

    /**
     * 删除指定活动商品关联
     * @param activityId 活动ID
     * @param productId 商品ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_activity_product WHERE activity_id = #{activityId} AND product_id = #{productId}")
    int deleteByActivityAndProduct(@Param("activityId") Long activityId, 
                                   @Param("productId") Long productId);
}
