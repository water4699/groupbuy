package com.groupbuy.interceptor;

import com.groupbuy.entity.OperationLog;
import com.groupbuy.mapper.OperationLogMapper;
import com.groupbuy.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 操作日志拦截器
 * 记录管理员的写操作（POST/PUT/DELETE）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogInterceptor implements HandlerInterceptor {

    private final OperationLogMapper logMapper;

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                 Object handler, Exception ex) {
        String method = request.getMethod();
        // 只记录写操作
        if ("GET".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method)) {
            return;
        }

        try {
            Long userId = UserContext.getUserId();
            if (userId == null) return; // 未登录的请求不记录

            OperationLog opLog = new OperationLog();
            opLog.setUserId(userId);
            opLog.setUsername(UserContext.getUsername());
            opLog.setRequestUrl(request.getRequestURI());
            opLog.setRequestMethod(method);
            opLog.setIp(getClientIp(request));

            // 根据URL和方法推断模块和操作
            String uri = request.getRequestURI();
            opLog.setModule(inferModule(uri));
            opLog.setAction(inferAction(method));
            opLog.setDescription(inferDescription(method, uri));

            logMapper.insert(opLog);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    private String inferModule(String uri) {
        if (uri.contains("/products")) return "商品管理";
        if (uri.contains("/orders")) return "订单管理";
        if (uri.contains("/activities")) return "团购活动";
        if (uri.contains("/leader")) return "团长管理";
        if (uri.contains("/categories")) return "分类管理";
        if (uri.contains("/auth")) return "用户认证";
        if (uri.contains("/addresses")) return "收货地址";
        if (uri.contains("/messages")) return "消息通知";
        if (uri.contains("/smart")) return "智能分析";
        if (uri.contains("/upload")) return "文件上传";
        return "其他";
    }

    private String inferAction(String method) {
        switch (method.toUpperCase()) {
            case "POST": return "CREATE";
            case "PUT": return "UPDATE";
            case "DELETE": return "DELETE";
            default: return method;
        }
    }

    private String inferDescription(String method, String uri) {
        String module = inferModule(uri);
        switch (method.toUpperCase()) {
            case "POST": return "新增" + module + "记录";
            case "PUT": return "更新" + module + "记录";
            case "DELETE": return "删除" + module + "记录";
            default: return method + " " + uri;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
