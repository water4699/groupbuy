package com.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.ProductRequest;
import com.groupbuy.dto.response.ProductResponse;
import com.groupbuy.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService extends IService<Product> {

    /**
     * 创建商品
     * @param request 商品信息
     * @return 创建成功的商品信息
     */
    ProductResponse createProduct(ProductRequest request);

    /**
     * 更新商品信息
     * @param id 商品ID
     * @param request 商品信息
     * @return 更新后的商品信息
     */
    ProductResponse updateProduct(Long id, ProductRequest request);

    /**
     * 删除商品（逻辑删除）
     * @param id 商品ID
     * @return 是否删除成功
     */
    boolean deleteProduct(Long id);

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return 商品详情
     */
    ProductResponse getProductDetail(Long id);

    /**
     * 分页查询商品列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param categoryId 分类ID（可选）
     * @param keyword 关键词（可选）
     * @param status 状态（可选）
     * @return 分页商品列表
     */
    IPage<ProductResponse> listProducts(Integer pageNum, Integer pageSize,
                                        Long categoryId, String keyword, Integer status);

    /**
     * 商品上架
     * @param id 商品ID
     * @return 是否操作成功
     */
    boolean putOnSale(Long id);

    /**
     * 商品下架
     * @param id 商品ID
     * @return 是否操作成功
     */
    boolean putOffSale(Long id);

    /**
     * 更新商品库存
     * @param id 商品ID
     * @param stock 新库存数量
     * @return 是否更新成功
     */
    boolean updateStock(Long id, Integer stock);

    /**
     * 获取热销商品列表
     * @param limit 数量限制
     * @return 热销商品列表
     */
    List<ProductResponse> getHotProducts(Integer limit);

    /**
     * 根据分类获取商品列表
     * @param categoryId 分类ID
     * @return 商品列表
     */
    List<ProductResponse> getProductsByCategory(Long categoryId);

    /**
     * 获取低库存预警商品
     * @param threshold 库存阈值
     * @return 低库存商品列表
     */
    List<ProductResponse> getLowStockProducts(Integer threshold);
}
