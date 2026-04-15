package com.aiplatform.observable.service;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.dto.TraceDTO;
import com.aiplatform.observable.entity.Span;
import com.aiplatform.observable.entity.Trace;
import com.aiplatform.observable.mapper.SpanMapper;
import com.aiplatform.observable.mapper.TraceMapper;
import com.aiplatform.observable.service.impl.TraceServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceServiceTest {

    @Mock
    private TraceMapper traceMapper;

    @Mock
    private SpanMapper spanMapper;

    @InjectMocks
    private TraceServiceImpl traceService;

    private Trace mockTrace;
    private Span mockSpan;

    @BeforeEach
    void setUp() {
        mockTrace = createMockTrace("trace-123", "test-app");
        mockSpan = createMockSpan("span-456", "trace-123", null, "LLM");
    }

    @Test
    @DisplayName("Trace 列表查询 - 返回分页结果")
    void testListTraces_returnsPaginatedResult() {
        // Given
        Page<Trace> mockPage = new Page<>(1, 20, 1);
        mockPage.setRecords(List.of(mockTrace));
        mockPage.setTotal(1);
        
        when(traceMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        // When
        PageResult<TraceDTO> result = traceService.listTraces(1, 20, null, null);

        // Then
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getPageNum()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(20);
        assertThat(result.getRecords().get(0).getTraceId()).isEqualTo("trace-123");
    }

    @Test
    @DisplayName("Trace 列表查询 - 按应用名称过滤")
    void testListTraces_withAppName_filterByAppName() {
        // Given
        Page<Trace> mockPage = new Page<>(1, 20, 1);
        mockPage.setRecords(List.of(mockTrace));
        mockPage.setTotal(1);
        
        when(traceMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        // When
        PageResult<TraceDTO> result = traceService.listTraces(1, 20, "test-app", null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getAppName()).isEqualTo("test-app");
    }

    @Test
    @DisplayName("Trace 详情查询 - 返回 Trace 和 Span 树")
    void testGetTraceDetail_returnsTraceWithSpans() {
        // Given
        when(traceMapper.selectByTraceId("trace-123")).thenReturn(mockTrace);
        when(spanMapper.selectByTraceId("trace-123")).thenReturn(List.of(mockSpan));

        // When
        TraceDTO result = traceService.getTraceDetail("trace-123");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTraceId()).isEqualTo("trace-123");
    }

    @Test
    @DisplayName("Span 详情查询 - 返回 Span 信息")
    void testGetSpanDetail_returnsSpan() {
        // Given
        when(spanMapper.selectBySpanId("span-456")).thenReturn(mockSpan);

        // When
        SpanDTO result = traceService.getSpanDetail("span-456");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSpanId()).isEqualTo("span-456");
        assertThat(result.getType()).isEqualTo("LLM");
    }

    @Test
    @DisplayName("Observations 查询 - 按类型过滤")
    void testListObservations_filterByType() {
        // Given
        Page<Span> mockPage = new Page<>(1, 20, 1);
        mockPage.setRecords(List.of(mockSpan));
        mockPage.setTotal(1);
        
        when(spanMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        // When
        PageResult<SpanDTO> result = traceService.listObservations(1, 20, "LLM");

        // Then
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getType()).isEqualTo("LLM");
    }

    private Trace createMockTrace(String traceId, String appName) {
        Trace trace = new Trace();
        trace.setId(1L);
        trace.setTraceId(traceId);
        trace.setAppName(appName);
        trace.setInput("test input");
        trace.setOutput("test output");
        trace.setTokenInput(10);
        trace.setTokenOutput(20);
        trace.setTotalLatencyMs(100L);
        trace.setStatus("SUCCESS");
        trace.setStartedAt(LocalDateTime.now());
        trace.setEndedAt(LocalDateTime.now());
        return trace;
    }

    private Span createMockSpan(String spanId, String traceId, String parentSpanId, String type) {
        Span span = new Span();
        span.setId(1L);
        span.setSpanId(spanId);
        span.setTraceId(traceId);
        span.setParentSpanId(parentSpanId);
        span.setType(type);
        span.setName("test span");
        span.setInput("span input");
        span.setOutput("span output");
        span.setLatencyMs(50L);
        span.setStatus("SUCCESS");
        span.setStartedAt(LocalDateTime.now());
        span.setEndedAt(LocalDateTime.now());
        return span;
    }
}
