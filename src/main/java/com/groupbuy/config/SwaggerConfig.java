package com.groupbuy.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3.0 文档配置
 * 访问地址：http://localhost:8080/swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("社区团购管理与决策优化系统 API")
                        .version("1.0.0")
                        .description("基于 Spring Boot 和智能算法的社区团购管理系统 — 本科毕业设计\n\n"
                                + "## 功能模块\n"
                                + "- 用户管理（注册/登录/JWT认证）\n"
                                + "- 商品管理（CRUD/上下架/库存预警）\n"
                                + "- 分类管理（树形结构）\n"
                                + "- 团购活动管理\n"
                                + "- 订单管理（全流程状态流转）\n"
                                + "- 团长管理（申请/审核/佣金）\n"
                                + "- 智能算法（销量预测/协同过滤推荐/库存优化）\n"
                                + "- 管理后台仪表盘\n")
                        .contact(new Contact().name("毕业设计")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer"))
                .schemaRequirement("Bearer", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT 认证令牌，格式: Bearer {token}"));
    }
}
