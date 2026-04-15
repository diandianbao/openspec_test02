package com.aiplatform.observable.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("可观测服务 API")
                        .version("1.0.0")
                        .description("AI 运营平台可观测服务 RESTful API 文档")
                        .contact(new Contact()
                                .name("AI Platform Team")
                                .email("dev@ai-platform.com")))
                .servers(List.of(
                        new Server().url("/api").description("生产环境"),
                        new Server().url("http://localhost:8082").description("开发环境")));
    }
}
