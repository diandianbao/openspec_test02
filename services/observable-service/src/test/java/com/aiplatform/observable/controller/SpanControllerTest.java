package com.aiplatform.observable.controller;

import com.aiplatform.observable.common.Result;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.service.TraceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SpanController.class)
@ActiveProfiles("test")
class SpanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TraceService traceService;

    @Test
    @DisplayName("获取 Span 详情 - 成功返回")
    void testGetSpanDetail_success() throws Exception {
        // Given
        SpanDTO mockSpan = new SpanDTO();
        mockSpan.setSpanId("span-456");
        when(traceService.getSpanDetail(anyString())).thenReturn(mockSpan);

        // When & Then
        mockMvc.perform(get("/api/observable/spans/{spanId}", "span-456")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.spanId").value("span-456"));
    }

    @Test
    @DisplayName("获取 Span 详情 - Span 不存在返回 404")
    void testGetSpanDetail_notFound() throws Exception {
        // Given
        when(traceService.getSpanDetail(anyString())).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/observable/spans/{spanId}", "non-existent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }
}
