package com.aiplatform.observable.service;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.dto.TraceDTO;

import java.util.List;

public interface TraceService {

    /**
     * 查询 Trace 列表
     */
    PageResult<TraceDTO> listTraces(Integer pageNum, Integer pageSize, String appName, String status);

    /**
     * 查询 Trace 详情（包含 Span 树形结构）
     */
    TraceDTO getTraceDetail(String traceId);

    /**
     * 查询 Span 详情
     */
    SpanDTO getSpanDetail(String spanId);

    /**
     * 查询 Observations（按类型过滤）
     */
    PageResult<SpanDTO> listObservations(Integer pageNum, Integer pageSize, String type);
}
