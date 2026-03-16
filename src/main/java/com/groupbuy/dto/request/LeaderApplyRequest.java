package com.groupbuy.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 团长申请请求DTO
 */
@Data
public class LeaderApplyRequest {

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 团长姓名 */
    @NotBlank(message = "姓名不能为空")
    private String name;

    /** 联系电话 */
    @NotBlank(message = "联系电话不能为空")
    private String phone;

    /** 所属社区/小区名称 */
    @NotBlank(message = "社区名称不能为空")
    private String community;

    /** 详细地址（自提点地址） */
    @NotBlank(message = "详细地址不能为空")
    private String address;

    /** 身份证号 */
    private String idCard;
}
