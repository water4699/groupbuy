package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.groupbuy.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品分类数据访问接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 根据分类名称查询
     * @param name 分类名称
     * @return 分类实体
     */
    @Select("SELECT * FROM t_category WHERE name = #{name} AND deleted = 0")
    Category selectByName(@Param("name") String name);

    /**
     * 查询子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    @Select("SELECT * FROM t_category WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort_order DESC")
    List<Category> selectByParentId(@Param("parentId") Long parentId);

    /**
     * 统计子分类数量
     * @param parentId 父分类ID
     * @return 子分类数量
     */
    @Select("SELECT COUNT(1) FROM t_category WHERE parent_id = #{parentId} AND deleted = 0")
    int countByParentId(@Param("parentId") Long parentId);

    /**
     * 查询所有启用的分类
     * @return 分类列表
     */
    @Select("SELECT * FROM t_category WHERE status = 1 AND deleted = 0 ORDER BY sort_order DESC")
    List<Category> selectAllEnabled();
}
