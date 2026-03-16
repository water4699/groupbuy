package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.groupbuy.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品数据访问接口
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 分页查询商品列表（支持多条件筛选）
     * @param page 分页参数
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词搜索（可选）
     * @param status 商品状态（可选）
     * @return 分页结果
     */
    IPage<Product> selectProductPage(Page<Product> page,
                                     @Param("categoryId") Long categoryId,
                                     @Param("keyword") String keyword,
                                     @Param("status") Integer status);

    /**
     * 查询热销商品列表
     * @param limit 数量限制
     * @return 热销商品列表
     */
    @Select("SELECT * FROM t_product WHERE status = 1 AND deleted = 0 ORDER BY sales DESC LIMIT #{limit}")
    List<Product> selectHotProducts(@Param("limit") Integer limit);

    /**
     * 查询指定分类下的商品
     * @param categoryId 分类ID
     * @return 商品列表
     */
    @Select("SELECT * FROM t_product WHERE category_id = #{categoryId} AND deleted = 0 ORDER BY sort_order")
    List<Product> selectByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 批量更新商品库存（扣减）
     * @param productId 商品ID
     * @param quantity 扣减数量
     * @return 影响行数
     */
    @Update("UPDATE t_product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 增加商品销量
     * @param productId 商品ID
     * @param quantity 增加数量
     * @return 影响行数
     */
    @Update("UPDATE t_product SET sales = sales + #{quantity} WHERE id = #{productId}")
    int increaseSales(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 查询库存不足的商品（用于预警）
     * @param threshold 库存阈值
     * @return 低库存商品列表
     */
    @Select("SELECT * FROM t_product WHERE stock <= #{threshold} AND status = 1 AND deleted = 0 ORDER BY stock ASC")
    List<Product> selectLowStockProducts(@Param("threshold") Integer threshold);
}
