package com.groupbuy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.CategoryRequest;
import com.groupbuy.dto.response.CategoryResponse;
import com.groupbuy.entity.Category;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 创建分类
     * @param request 分类信息
     * @return 创建成功的分类信息
     */
    CategoryResponse createCategory(CategoryRequest request);

    /**
     * 更新分类信息
     * @param id 分类ID
     * @param request 分类信息
     * @return 更新后的分类信息
     */
    CategoryResponse updateCategory(Long id, CategoryRequest request);

    /**
     * 删除分类
     * @param id 分类ID
     * @return 是否删除成功
     */
    boolean deleteCategory(Long id);

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    CategoryResponse getCategoryDetail(Long id);

    /**
     * 获取所有分类（树形结构）
     * @return 分类树
     */
    List<CategoryResponse> getCategoryTree();

    /**
     * 获取所有启用的分类列表
     * @return 分类列表
     */
    List<CategoryResponse> listEnabledCategories();

    /**
     * 启用/禁用分类
     * @param id 分类ID
     * @param status 状态
     * @return 是否操作成功
     */
    boolean updateCategoryStatus(Long id, Integer status);
}
