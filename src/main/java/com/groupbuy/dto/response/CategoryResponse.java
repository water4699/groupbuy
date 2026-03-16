package com.groupbuy.dto.response;

import com.groupbuy.entity.Category;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品分类响应DTO
 */
@Data
public class CategoryResponse {

    /** 分类ID */
    private Long id;

    /** 分类名称 */
    private String name;

    /** 分类图标URL */
    private String icon;

    /** 父分类ID */
    private Long parentId;

    /** 排序权重 */
    private Integer sortOrder;

    /** 状态：0-禁用, 1-启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 子分类列表（树形结构时使用） */
    private List<CategoryResponse> children;

    /**
     * 从实体转换为响应DTO
     * @param category 分类实体
     * @return 分类响应DTO
     */
    public static CategoryResponse fromEntity(Category category) {
        if (category == null) {
            return null;
        }
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setIcon(category.getIcon());
        response.setParentId(category.getParentId());
        response.setSortOrder(category.getSortOrder());
        response.setStatus(category.getStatus());
        response.setCreateTime(category.getCreateTime());
        response.setUpdateTime(category.getUpdateTime());
        return response;
    }
}
