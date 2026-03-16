package com.groupbuy.dto.response;

import lombok.Data;
import java.io.Serializable;

/**
 * 登录响应DTO
 * 包含登录成功后返回的用户信息和 JWT 令牌
 */
@Data
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** JWT 访问令牌 */
    private String token;

    /** 令牌类型 */
    private String tokenType = "Bearer";

    /** 用户信息 */
    private UserResponse user;
}
