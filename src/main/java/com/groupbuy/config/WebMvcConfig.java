package com.groupbuy.config;

import com.groupbuy.interceptor.AdminInterceptor;
import com.groupbuy.interceptor.JwtInterceptor;
import com.groupbuy.interceptor.OperationLogInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 注册 JWT 认证拦截器和角色权限拦截器
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final AdminInterceptor adminInterceptor;
    private final OperationLogInterceptor operationLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT 认证拦截器 — 拦截所有 /api/** 请求
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        // 登录注册等公开接口
                        "/api/auth/**",
                        // 公开查询接口（商品列表、活动列表、分类等）
                        "/api/products/**",
                        "/api/categories/**",
                        "/api/activities/**",
                        "/api/leaders/**",
                        // 健康检查
                        "/health",
                        // Swagger 文档
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        // 智能算法公开接口
                        "/api/smart/**",
                        // 文件上传
                        "/api/upload"
                );

        // 管理员权限拦截器 — 拦截 /api/admin/** 请求
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");

        // 操作日志拦截器 — 记录所有写操作
        registry.addInterceptor(operationLogInterceptor)
                .addPathPatterns("/api/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件目录为静态资源
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
