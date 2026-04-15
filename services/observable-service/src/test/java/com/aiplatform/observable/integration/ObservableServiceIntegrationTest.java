package com.aiplatform.observable.integration;

import com.aiplatform.observable.common.ObjectMapperFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 可观测服务集成测试
 * 
 * 测试整个应用的 HTTP 接口，包括 Controller、Service、Mapper 层的完整流程
 * 
 * 注意：这些测试需要配置真实的数据库连接
 * 在实际项目中，应该使用 Testcontainers 或嵌入式数据库进行测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ObservableServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    public ObservableServiceIntegrationTest() {
        this.objectMapper = ObjectMapperFactory.createObjectMapper();
    }

    @Test
    @DisplayName("Swagger UI 访问验证")
    void testSwaggerUi() throws Exception {
        // 验证 Swagger UI 页面可访问
        mockMvc.perform(get("/swagger-ui.html")
                .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("OpenAPI JSON 访问验证")
    void testOpenApiJson() throws Exception {
        // 验证 OpenAPI JSON 文档可访问
        MvcResult result = mockMvc.perform(get("/v3/api-docs")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(response);
        
        // 验证 OpenAPI 文档结构
        assert jsonNode.has("openapi") : "OpenAPI 文档必须包含 openapi 字段";
        assert jsonNode.has("info") : "OpenAPI 文档必须包含 info 字段";
        assert jsonNode.has("paths") : "OpenAPI 文档必须包含 paths 字段";
        
        // 验证 API 路径
        JsonNode paths = jsonNode.get("paths");
        assert paths.has("/api/observable/traces") : "必须包含 traces 接口";
        assert paths.has("/api/observable/spans/{spanId}") : "必须包含 spans 接口";
        assert paths.has("/api/observable/observations") : "必须包含 observations 接口";
    }

    @Test
    @DisplayName("API 文档验证 - Trace 接口定义")
    void testApiDocsTraceEndpoints() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(response);
        JsonNode paths = jsonNode.get("paths");
        JsonNode tracesPath = paths.get("/api/observable/traces");
        
        // 验证 GET 方法定义
        assert tracesPath.has("get") : "traces 接口必须定义 GET 方法";
        JsonNode getOperation = tracesPath.get("get");
        assert getOperation.has("summary") : "GET 操作必须包含 summary";
        assert getOperation.has("operationId") : "GET 操作必须包含 operationId";
    }

    @Test
    @DisplayName("API 文档验证 - 分页参数")
    void testApiDocsPaginationParams() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(response);
        JsonNode paths = jsonNode.get("paths");
        JsonNode tracesPath = paths.get("/api/observable/traces");
        JsonNode parameters = tracesPath.get("get").get("parameters");
        
        // 验证分页参数存在
        boolean hasPageNum = false;
        boolean hasPageSize = false;
        
        for (JsonNode param : parameters) {
            if ("pageNum".equals(param.get("name").asText())) {
                hasPageNum = true;
            }
            if ("pageSize".equals(param.get("name").asText())) {
                hasPageSize = true;
            }
        }
        
        assert hasPageNum : "必须包含 pageNum 参数";
        assert hasPageSize : "必须包含 pageSize 参数";
    }
}
