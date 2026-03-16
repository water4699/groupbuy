package com.groupbuy.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 商品分类请求DTO
 */
@Data
public class CategoryRequest {

    /** 分类名称 */
    @NotBlank(message = "分类名称不能为空")
    private String name;

    /** 分类图标URL */
    private String icon;

    /** 父分类ID */
    private Long parentId;

    /** 排序权重 */
    private Integer sortOrder;
}
