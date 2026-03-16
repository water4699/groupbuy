package com.groupbuy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.groupbuy.common.Result;
import com.groupbuy.dto.request.ProductRequest;
import com.groupbuy.dto.response.ProductResponse;
import com.groupbuy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 商品管理控制器
 * 提供商品的增删改查、上下架等接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 创建商品（管理员）
     * POST /api/admin/products
     */
    @PostMapping("/admin/products")
    public Result<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        log.info("创建商品请求: name={}", request.getName());
        ProductResponse response = productService.createProduct(request);
        return Result.success("商品创建成功", response);
    }

    /**
     * 更新商品信息（管理员）
     * PUT /api/admin/products/{id}
     */
    @PutMapping("/admin/products/{id}")
    public Result<ProductResponse> updateProduct(@PathVariable Long id,
                                                 @Valid @RequestBody ProductRequest request) {
        log.info("更新商品请求: productId={}", id);
        ProductResponse response = productService.updateProduct(id, request);
        return Result.success("商品更新成功", response);
    }

    /**
     * 删除商品（管理员）
     * DELETE /api/admin/products/{id}
     */
    @DeleteMapping("/admin/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        log.info("删除商品请求: productId={}", id);
        productService.deleteProduct(id);
        return Result.success("商品删除成功", null);
    }

    /**
     * 商品上架（管理员）
     * PUT /api/admin/products/{id}/on-sale
     */
    @PutMapping("/admin/products/{id}/on-sale")
    public Result<Void> putOnSale(@PathVariable Long id) {
        log.info("商品上架请求: productId={}", id);
        productService.putOnSale(id);
        return Result.success("商品上架成功", null);
    }

    /**
     * 商品下架（管理员）
     * PUT /api/admin/products/{id}/off-sale
     */
    @PutMapping("/admin/products/{id}/off-sale")
    public Result<Void> putOffSale(@PathVariable Long id) {
        log.info("商品下架请求: productId={}", id);
        productService.putOffSale(id);
        return Result.success("商品下架成功", null);
    }

    /**
     * 更新商品库存（管理员）
     * PUT /api/admin/products/{id}/stock
     */
    @PutMapping("/admin/products/{id}/stock")
    public Result<Void> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        log.info("更新商品库存请求: productId={}, stock={}", id, stock);
        productService.updateStock(id, stock);
        return Result.success("库存更新成功", null);
    }

    /**
     * 获取商品详情（公开）
     * GET /api/products/{id}
     */
    @GetMapping("/products/{id}")
    public Result<ProductResponse> getProductDetail(@PathVariable Long id) {
        log.info("查询商品详情: productId={}", id);
        return Result.success(productService.getProductDetail(id));
    }

    /**
     * 分页查询商品列表（公开）
     * GET /api/products
     */
    @GetMapping("/products")
    public Result<IPage<ProductResponse>> listProducts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        log.info("分页查询商品: pageNum={}, pageSize={}", pageNum, pageSize);
        return Result.success(productService.listProducts(pageNum, pageSize, categoryId, keyword, status));
    }

    /**
     * 获取热销商品（公开）
     * GET /api/products/hot
     */
    @GetMapping("/products/hot")
    public Result<List<ProductResponse>> getHotProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("查询热销商品: limit={}", limit);
        return Result.success(productService.getHotProducts(limit));
    }

    /**
     * 根据分类获取商品（公开）
     * GET /api/products/category/{categoryId}
     */
    @GetMapping("/products/category/{categoryId}")
    public Result<List<ProductResponse>> getProductsByCategory(@PathVariable Long categoryId) {
        log.info("查询分类商品: categoryId={}", categoryId);
        return Result.success(productService.getProductsByCategory(categoryId));
    }

    /**
     * 获取低库存预警商品（管理员）
     * GET /api/admin/products/low-stock
     */
    @GetMapping("/admin/products/low-stock")
    public Result<List<ProductResponse>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {
        log.info("查询低库存商品: threshold={}", threshold);
        return Result.success(productService.getLowStockProducts(threshold));
    }
}
