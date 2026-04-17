package com.lv.rc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.service.ApiKey;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.spi.service.contexts.SecurityContext;

import java.util.List;

/**
 * Swagger 配置类
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        // Springfox 的“Authorize”能力需要在 Swagger 配置里声明一个安全方案
        // 后端 JWT 过滤器要求：header 必须是 Authorization: Bearer <token>
        ApiKey apiKey = new ApiKey("BearerAuth", "Authorization", "header");

        SecurityContext securityContext = SecurityContext.builder()
                .securityReferences(defaultAuth())
                .build();

        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .securitySchemes(List.of(apiKey))
                .securityContexts(List.of(securityContext))
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.lv.rc.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private List<SecurityReference> defaultAuth() {
        // AuthorizationScope 在本项目里不做细粒度限制，因此给空 scope
        AuthorizationScope[] scopes = new AuthorizationScope[0];
        return List.of(new SecurityReference("BearerAuth", scopes));
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("智能电影推荐系统 API 文档")
                .description("基于协同过滤算法、知识图谱和实时新片爬取的智能电影推荐系统")
                .contact(new Contact("ALE", "", ""))
                .version("1.0.0")
                .build();
    }
}