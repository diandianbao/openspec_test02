package com.aiplatform.observable.service.impl;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.dto.TraceDTO;
import com.aiplatform.observable.entity.Span;
import com.aiplatform.observable.entity.Trace;
import com.aiplatform.observable.mapper.SpanMapper;
import com.aiplatform.observable.mapper.TraceMapper;
import com.aiplatform.observable.service.TraceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private final TraceMapper traceMapper;
    private final SpanMapper spanMapper;

    @Override
    public PageResult<TraceDTO> listTraces(Integer pageNum, Integer pageSize, String appName, String status) {
        Page<Trace> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Trace> wrapper = new LambdaQueryWrapper<>();
        if (appName != null && !appName.isEmpty()) {
            wrapper.eq(Trace::getAppName, appName);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Trace::getStatus, status);
        }
        wrapper.orderByDesc(Trace::getStartedAt);
        
        Page<Trace> result = traceMapper.selectPage(page, wrapper);
        
        List<TraceDTO> dtos = result.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(dtos, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public TraceDTO getTraceDetail(String traceId) {
        Trace trace = traceMapper.selectByTraceId(traceId);
        if (trace == null) {
            return null;
        }
        
        TraceDTO dto = convertToDTO(trace);
        
        // 查询关联的 Span 并构建树形结构
        List<Span> spans = spanMapper.selectByTraceId(traceId);
        List<SpanDTO> spanTree = buildSpanTree(spans);
        
        return dto;
    }

    @Override
    public SpanDTO getSpanDetail(String spanId) {
        Span span = spanMapper.selectBySpanId(spanId);
        if (span == null) {
            return null;
        }
        return convertToSpanDTO(span);
    }

    @Override
    public PageResult<SpanDTO> listObservations(Integer pageNum, Integer pageSize, String type) {
        Page<Span> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Span> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Span::getType, type);
        }
        wrapper.orderByDesc(Span::getStartedAt);
        
        Page<Span> result = spanMapper.selectPage(page, wrapper);
        
        List<SpanDTO> dtos = result.getRecords().stream()
                .map(this::convertToSpanDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(dtos, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private TraceDTO convertToDTO(Trace trace) {
        TraceDTO dto = new TraceDTO();
        dto.setId(trace.getId());
        dto.setTraceId(trace.getTraceId());
        dto.setAppName(trace.getAppName());
        dto.setInput(trace.getInput());
        dto.setOutput(trace.getOutput());
        dto.setTokenInput(trace.getTokenInput());
        dto.setTokenOutput(trace.getTokenOutput());
        dto.setTotalLatencyMs(trace.getTotalLatencyMs());
        dto.setStatus(trace.getStatus());
        dto.setErrorMessage(trace.getErrorMessage());
        dto.setMetadata(trace.getMetadata());
        dto.setStartedAt(trace.getStartedAt());
        dto.setEndedAt(trace.getEndedAt());
        return dto;
    }

    private SpanDTO convertToSpanDTO(Span span) {
        SpanDTO dto = new SpanDTO();
        dto.setId(span.getId());
        dto.setTraceId(span.getTraceId());
        dto.setSpanId(span.getSpanId());
        dto.setParentSpanId(span.getParentSpanId());
        dto.setType(span.getType());
        dto.setName(span.getName());
        dto.setInput(span.getInput());
        dto.setOutput(span.getOutput());
        dto.setTokenInput(span.getTokenInput());
        dto.setTokenOutput(span.getTokenOutput());
        dto.setLatencyMs(span.getLatencyMs());
        dto.setStatus(span.getStatus());
        dto.setErrorMessage(span.getErrorMessage());
        dto.setMetadata(span.getMetadata());
        dto.setStartedAt(span.getStartedAt());
        dto.setEndedAt(span.getEndedAt());
        return dto;
    }

    private List<SpanDTO> buildSpanTree(List<Span> spans) {
        if (spans == null || spans.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 转换为 DTO
        Map<String, SpanDTO> spanMap = spans.stream()
                .map(this::convertToSpanDTO)
                .collect(Collectors.toMap(SpanDTO::getSpanId, dto -> dto));
        
        // 构建树形结构
        List<SpanDTO> rootSpans = new ArrayList<>();
        for (SpanDTO span : spanMap.values()) {
            if (span.getParentSpanId() == null || span.getParentSpanId().isEmpty()) {
                rootSpans.add(span);
            } else {
                SpanDTO parent = spanMap.get(span.getParentSpanId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(span);
                }
            }
        }
        
        return rootSpans;
    }
}
