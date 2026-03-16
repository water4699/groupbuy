package com.groupbuy.controller;

import com.groupbuy.common.Result;
import com.groupbuy.dto.request.CategoryRequest;
import com.groupbuy.dto.response.CategoryResponse;
import com.groupbuy.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 商品分类控制器
 * 提供分类的增删改查接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 创建分类（管理员）
     * POST /api/admin/categories
     */
    @PostMapping("/admin/categories")
    public Result<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        log.info("创建分类请求: name={}", request.getName());
        CategoryResponse response = categoryService.createCategory(request);
        return Result.success("分类创建成功", response);
    }

    /**
     * 更新分类（管理员）
     * PUT /api/admin/categories/{id}
     */
    @PutMapping("/admin/categories/{id}")
    public Result<CategoryResponse> updateCategory(@PathVariable Long id,
                                                   @Valid @RequestBody CategoryRequest request) {
        log.info("更新分类请求: categoryId={}", id);
        CategoryResponse response = categoryService.updateCategory(id, request);
        return Result.success("分类更新成功", response);
    }

    /**
     * 删除分类（管理员）
     * DELETE /api/admin/categories/{id}
     */
    @DeleteMapping("/admin/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        log.info("删除分类请求: categoryId={}", id);
        categoryService.deleteCategory(id);
        return Result.success("分类删除成功", null);
    }

    /**
     * 启用/禁用分类（管理员）
     * PUT /api/admin/categories/{id}/status
     */
    @PutMapping("/admin/categories/{id}/status")
    public Result<Void> updateCategoryStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("更新分类状态请求: categoryId={}, status={}", id, status);
        categoryService.updateCategoryStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 获取分类详情
     * GET /api/categories/{id}
     */
    @GetMapping("/categories/{id}")
    public Result<CategoryResponse> getCategoryDetail(@PathVariable Long id) {
        log.info("查询分类详情: categoryId={}", id);
        return Result.success(categoryService.getCategoryDetail(id));
    }

    /**
     * 获取分类树（公开）
     * GET /api/categories/tree
     */
    @GetMapping("/categories/tree")
    public Result<List<CategoryResponse>> getCategoryTree() {
        log.info("查询分类树");
        return Result.success(categoryService.getCategoryTree());
    }

    /**
     * 获取所有启用的分类（公开）
     * GET /api/categories
     */
    @GetMapping("/categories")
    public Result<List<CategoryResponse>> listCategories() {
        log.info("查询所有启用的分类");
        return Result.success(categoryService.listEnabledCategories());
    }
}
