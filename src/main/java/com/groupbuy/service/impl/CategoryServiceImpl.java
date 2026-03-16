package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.CategoryRequest;
import com.groupbuy.dto.response.CategoryResponse;
import com.groupbuy.entity.Category;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.CategoryMapper;
import com.groupbuy.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("创建分类: name={}", request.getName());
        // 校验分类名称是否重复
        Category existing = categoryMapper.selectByName(request.getName());
        if (existing != null) {
            throw new BusinessException(400, "分类名称已存在");
        }
        // 如有父分类，校验父分类是否存在
        if (request.getParentId() != null && request.getParentId() > 0) {
            Category parent = this.getById(request.getParentId());
            if (parent == null) {
                throw new BusinessException(404, "父分类不存在");
            }
        }
        // 构建分类实体
        Category category = new Category();
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        category.setParentId(request.getParentId() != null ? request.getParentId() : 0L);
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        category.setStatus(1); // 默认启用
        category.setDeleted(0);
        // 保存分类
        this.save(category);
        log.info("分类创建成功: categoryId={}", category.getId());
        return CategoryResponse.fromEntity(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        log.info("更新分类: categoryId={}", id);
        // 校验分类是否存在
        Category category = this.getById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        // 校验名称是否与其他分类重复
        Category existing = categoryMapper.selectByName(request.getName());
        if (existing != null && !existing.getId().equals(id)) {
            throw new BusinessException(400, "分类名称已存在");
        }
        // 更新分类信息
        category.setName(request.getName());
        category.setIcon(request.getIcon());
        if (request.getParentId() != null) {
            category.setParentId(request.getParentId());
        }
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        this.updateById(category);
        log.info("分类更新成功: categoryId={}", id);
        return CategoryResponse.fromEntity(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        log.info("删除分类: categoryId={}", id);
        // 校验分类是否存在
        Category category = this.getById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        // 检查是否有子分类
        int childCount = categoryMapper.countByParentId(id);
        if (childCount > 0) {
            throw new BusinessException(400, "该分类下存在子分类，无法删除");
        }
        // 执行逻辑删除
        boolean result = this.removeById(id);
        log.info("分类删除成功: categoryId={}", id);
        return result;
    }

    @Override
    public CategoryResponse getCategoryDetail(Long id) {
        log.info("查询分类详情: categoryId={}", id);
        if (id == null) {
            throw new BusinessException(400, "分类ID不能为空");
        }
        Category category = this.getById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        return CategoryResponse.fromEntity(category);
    }

    @Override
    public List<CategoryResponse> getCategoryTree() {
        log.info("查询分类树");
        // 查询所有分类
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Category::getSortOrder);
        List<Category> allCategories = this.list(wrapper);
        // 转换为响应DTO
        List<CategoryResponse> allResponses = allCategories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        // 构建树形结构
        return buildTree(allResponses, 0L);
    }

    @Override
    public List<CategoryResponse> listEnabledCategories() {
        log.info("查询所有启用的分类");
        List<Category> categories = categoryMapper.selectAllEnabled();
        return categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategoryStatus(Long id, Integer status) {
        log.info("更新分类状态: categoryId={}, status={}", id, status);
        Category category = this.getById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        category.setStatus(status);
        boolean result = this.updateById(category);
        log.info("分类状态更新成功: categoryId={}", id);
        return result;
    }

    /**
     * 构建树形结构
     * @param allCategories 所有分类
     * @param parentId 父分类ID
     * @return 树形分类列表
     */
    private List<CategoryResponse> buildTree(List<CategoryResponse> allCategories, Long parentId) {
        List<CategoryResponse> tree = new ArrayList<>();
        for (CategoryResponse category : allCategories) {
            if (parentId.equals(category.getParentId())) {
                // 递归查找子分类
                List<CategoryResponse> children = buildTree(allCategories, category.getId());
                category.setChildren(children.isEmpty() ? null : children);
                tree.add(category);
            }
        }
        return tree;
    }
}
