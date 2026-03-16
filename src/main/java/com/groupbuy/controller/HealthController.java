package com.groupbuy.controller;

import com.groupbuy.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 * 用于验证系统是否正常运行
 */
@RestController
public class HealthController {

    /**
     * 健康检查接口
     * GET /health
     * @return "ok"
     */
    @GetMapping("/health")
    public String health() {
        return "ok";
    }

    /**
     * 系统状态接口
     * GET /status
     * @return 系统状态信息
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> statusInfo = new HashMap<>();
        statusInfo.put("application", "社区团购管理与决策优化系统");
        statusInfo.put("version", "1.0.0");
        statusInfo.put("status", "running");
        statusInfo.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        statusInfo.put("javaVersion", System.getProperty("java.version"));
        return Result.success("系统运行正常", statusInfo);
    }
}
