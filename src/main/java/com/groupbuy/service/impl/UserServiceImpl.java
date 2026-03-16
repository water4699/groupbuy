package com.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.groupbuy.dto.request.LoginRequest;
import com.groupbuy.dto.request.RegisterRequest;
import com.groupbuy.dto.request.UserUpdateRequest;
import com.groupbuy.dto.response.LoginResponse;
import com.groupbuy.dto.response.UserResponse;
import com.groupbuy.entity.User;
import com.groupbuy.exception.BusinessException;
import com.groupbuy.mapper.UserMapper;
import com.groupbuy.service.UserService;
import com.groupbuy.util.JwtUtil;
import com.groupbuy.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("用户登录: username={}", request.getUsername());
        // 1. 根据用户名查询用户
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw BusinessException.badRequest("用户名或密码错误");
        }
        // 2. 校验账号状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw BusinessException.forbidden("账号已被禁用，请联系管理员");
        }
        // 3. 验证密码（BCrypt）
        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }
        // 4. 生成 JWT 令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        // 5. 封装响应
        UserResponse userResponse = UserResponse.fromEntity(user);
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setToken(token);
        response.setUser(userResponse);
        log.info("用户登录成功: userId={}", user.getId());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponse register(RegisterRequest request) {
        log.info("用户注册: username={}", request.getUsername());
        // 1. 校验两次密码是否一致
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw BusinessException.badRequest("两次输入的密码不一致");
        }
        // 2. 校验用户名是否已存在
        if (userMapper.existsByUsername(request.getUsername()) > 0) {
            throw BusinessException.badRequest("用户名已被注册");
        }
        // 3. 校验手机号是否已存在
        if (userMapper.existsByPhone(request.getPhone()) > 0) {
            throw BusinessException.badRequest("手机号已被注册");
        }
        // 4. 构建用户实体并加密密码
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setRole("USER"); // 默认普通用户
        user.setStatus(1);    // 默认启用
        user.setDeleted(0);
        // 5. 保存到数据库
        this.save(user);
        log.info("用户注册成功: userId={}", user.getId());
        return UserResponse.fromEntity(user);
    }

    @Override
    public UserResponse getCurrentUser() {
        // 由拦截器从ThreadLocal中获取，这里提供通过userId查询的方式
        return null;
    }

    @Override
    public UserResponse updateProfile(UserUpdateRequest request) {
        // 需要通过拦截器获取当前用户ID，这里暂时通过参数传递
        return null;
    }

    @Override
    public boolean changePassword(String oldPassword, String newPassword) {
        return false;
    }

    @Override
    public IPage<UserResponse> listUsers(Integer pageNum, Integer pageSize, String role, String keyword) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        IPage<User> userPage = this.page(page, wrapper);
        return userPage.convert(UserResponse::fromEntity);
    }

    @Override
    public boolean updateUserStatus(Long userId, Integer status) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        user.setStatus(status);
        return this.updateById(user);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return UserResponse.fromEntity(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return UserResponse.fromEntity(user);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userMapper.existsByUsername(username) > 0;
    }

    @Override
    public boolean existsByPhone(String phone) {
        return userMapper.existsByPhone(phone) > 0;
    }
}
