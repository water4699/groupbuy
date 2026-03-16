package com.groupbuy.dto.response;

import com.groupbuy.entity.User;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户信息响应DTO
 * 用于返回给前端的用户信息（不包含敏感字段如密码）
 */
@Data
public class UserResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 用户角色 */
    private String role;

    /** 角色名称（中文） */
    private String roleName;

    /** 账号状态 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /**
     * 从 User 实体转换为 UserResponse
     * @param user 用户实体
     * @return 用户响应DTO
     */
    public static UserResponse fromEntity(User user) {
        if (user == null) {
            return null;
        }
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setPhone(user.getPhone());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setRoleName(getRoleName(user.getRole()));
        response.setStatus(user.getStatus());
        response.setCreateTime(user.getCreateTime());
        return response;
    }

    /**
     * 获取角色中文名称
     */
    private static String getRoleName(String role) {
        if (role == null) {
            return "未知";
        }
        switch (role) {
            case "ADMIN":
                return "管理员";
            case "LEADER":
                return "团长";
            case "USER":
            default:
                return "普通用户";
        }
    }
}
