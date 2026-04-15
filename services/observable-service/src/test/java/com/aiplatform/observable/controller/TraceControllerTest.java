package com.aiplatform.observable.controller;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.common.Result;
import com.aiplatform.observable.dto.TraceDTO;
import com.aiplatform.observable.service.TraceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TraceController.class)
@ActiveProfiles("test")
class TraceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TraceService traceService;

    @Test
    @DisplayName("获取 Trace 列表 - 成功返回分页数据")
    void testListTraces_success() throws Exception {
        // Given
        PageResult<TraceDTO> mockPage = new PageResult<>(List.of(new TraceDTO()), 1L, 1L, 20L);
        when(traceService.listTraces(any(), any(), any(), any())).thenReturn(mockPage);

        // When & Then
        mockMvc.perform(get("/api/observable/traces")
                .param("pageNum", "1")
                .param("pageSize", "20")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.pageNum").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(20));
    }

    @Test
    @DisplayName("获取 Trace 列表 - 带过滤条件")
    void testListTraces_withFilters() throws Exception {
        // Given
        PageResult<TraceDTO> mockPage = new PageResult<>(List.of(new TraceDTO()), 1L, 1L, 20L);
        when(traceService.listTraces(any(), any(), any(), any())).thenReturn(mockPage);

        // When & Then
        mockMvc.perform(get("/api/observable/traces")
                .param("pageNum", "1")
                .param("pageSize", "20")
                .param("appName", "test-app")
                .param("status", "SUCCESS")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("获取 Trace 详情 - 成功返回")
    void testGetTraceDetail_success() throws Exception {
        // Given
        TraceDTO mockTrace = new TraceDTO();
        mockTrace.setTraceId("trace-123");
        when(traceService.getTraceDetail(anyString())).thenReturn(mockTrace);

        // When & Then
        mockMvc.perform(get("/api/observable/traces/{traceId}", "trace-123")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.traceId").value("trace-123"));
    }

    @Test
    @DisplayName("获取 Trace 详情 - Trace 不存在返回 404")
    void testGetTraceDetail_notFound() throws Exception {
        // Given
        when(traceService.getTraceDetail(anyString())).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/observable/traces/{traceId}", "non-existent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }
}
