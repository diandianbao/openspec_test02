package com.aiplatform.observable.controller;

import com.aiplatform.observable.common.PageResult;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ObservationsController.class)
@ActiveProfiles("test")
class ObservationsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TraceService traceService;

    @Test
    @DisplayName("获取 Observations 列表 - 成功返回分页数据")
    void testListObservations_success() throws Exception {
        // Given
        PageResult<SpanDTO> mockPage = new PageResult<>(List.of(new SpanDTO()), 1L, 1L, 20L);
        when(traceService.listObservations(any(), any(), any())).thenReturn(mockPage);

        // When & Then
        mockMvc.perform(get("/api/observable/observations")
                .param("pageNum", "1")
                .param("pageSize", "20")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @DisplayName("获取 Observations 列表 - 按类型过滤")
    void testListObservations_withTypeFilter() throws Exception {
        // Given
        PageResult<SpanDTO> mockPage = new PageResult<>(List.of(new SpanDTO()), 1L, 1L, 20L);
        when(traceService.listObservations(any(), any(), any())).thenReturn(mockPage);

        // When & Then
        mockMvc.perform(get("/api/observable/observations")
                .param("pageNum", "1")
                .param("pageSize", "20")
                .param("type", "LLM")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
