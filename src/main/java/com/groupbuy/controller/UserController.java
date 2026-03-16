package com.groupbuy.controller;

import com.groupbuy.common.Result;
import com.groupbuy.dto.request.LoginRequest;
import com.groupbuy.dto.request.RegisterRequest;
import com.groupbuy.dto.response.LoginResponse;
import com.groupbuy.dto.response.UserResponse;
import com.groupbuy.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户管理控制器
 * 提供用户注册、登录、查询等接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     * POST /api/auth/register
     * 
     * @param request 注册请求（用户名、密码、确认密码、手机号）
     * @return 注册成功的用户信息
     */
    @PostMapping("/auth/register")
    public Result<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("收到注册请求: username={}", request.getUsername());
        UserResponse user = userService.register(request);
        return Result.success("注册成功", user);
    }

    /**
     * 用户登录
     * POST /api/auth/login
     * 
     * @param request 登录请求（用户名、密码）
     * @return 登录响应（含令牌和用户信息）
     */
    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("收到登录请求: username={}", request.getUsername());
        LoginResponse response = userService.login(request);
        return Result.success("登录成功", response);
    }

    /**
     * 获取当前用户信息
     * GET /api/user/info?userId=xxx
     * 
     * 注：简易版本通过参数传递用户ID，生产环境应从Token中解析
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/user/info")
    public Result<UserResponse> getUserInfo(@RequestParam Long userId) {
        log.info("查询用户信息: userId={}", userId);
        UserResponse user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 根据用户ID获取用户信息
     * GET /api/users/{id}
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/users/{id}")
    public Result<UserResponse> getUserById(@PathVariable Long id) {
        log.info("查询用户信息: userId={}", id);
        UserResponse user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 检查用户名是否可用
     * GET /api/auth/check-username?username=xxx
     * 
     * @param username 用户名
     * @return true-可用，false-已被使用
     */
    @GetMapping("/auth/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        if (exists) {
            return Result.success("用户名已被使用", false);
        }
        return Result.success("用户名可用", true);
    }

    /**
     * 检查手机号是否可用
     * GET /api/auth/check-phone?phone=xxx
     * 
     * @param phone 手机号
     * @return true-可用，false-已被使用
     */
    @GetMapping("/auth/check-phone")
    public Result<Boolean> checkPhone(@RequestParam String phone) {
        boolean exists = userService.existsByPhone(phone);
        if (exists) {
            return Result.success("手机号已被注册", false);
        }
        return Result.success("手机号可用", true);
    }
}
