package com.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.groupbuy.dto.request.LoginRequest;
import com.groupbuy.dto.request.RegisterRequest;
import com.groupbuy.dto.request.UserUpdateRequest;
import com.groupbuy.dto.response.LoginResponse;
import com.groupbuy.dto.response.UserResponse;
import com.groupbuy.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /** 用户登录 */
    LoginResponse login(LoginRequest request);

    /** 用户注册 */
    UserResponse register(RegisterRequest request);

    /** 获取当前登录用户信息 */
    UserResponse getCurrentUser();

    /** 更新个人资料 */
    UserResponse updateProfile(UserUpdateRequest request);

    /** 修改密码 */
    boolean changePassword(String oldPassword, String newPassword);

    /** 分页查询用户列表（管理员） */
    IPage<UserResponse> listUsers(Integer pageNum, Integer pageSize, String role, String keyword);

    /** 更新用户状态（启用/禁用） */
    boolean updateUserStatus(Long userId, Integer status);

    /** 根据用户ID获取用户信息 */
    UserResponse getUserById(Long userId);

    /** 根据用户名获取用户信息 */
    UserResponse getUserByUsername(String username);

    /** 检查用户名是否已存在 */
    boolean existsByUsername(String username);

    /** 检查手机号是否已存在 */
    boolean existsByPhone(String phone);
}
