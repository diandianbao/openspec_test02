package com.aiplatform.observable.controller;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.common.Result;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.dto.TraceDTO;
import com.aiplatform.observable.service.TraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Trace 管理", description = "Trace 相关接口")
@RestController
@RequestMapping("/api/observable/traces")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    @Operation(summary = "获取 Trace 列表", description = "分页获取 Trace 列表，支持过滤和排序")
    @GetMapping
    public Result<PageResult<TraceDTO>> listTraces(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize,
            @Parameter(description = "应用名称") @RequestParam(required = false) String appName,
            @Parameter(description = "状态") @RequestParam(required = false) String status) {
        
        PageResult<TraceDTO> result = traceService.listTraces(pageNum, pageSize, appName, status);
        return Result.success(result);
    }

    @Operation(summary = "获取 Trace 详情", description = "获取单个 Trace 的详细信息，包含 Span 树形结构")
    @GetMapping("/{traceId}")
    public Result<TraceDTO> getTraceDetail(
            @Parameter(description = "Trace ID") @PathVariable String traceId) {
        
        TraceDTO result = traceService.getTraceDetail(traceId);
        if (result == null) {
            return Result.error(404, "Trace not found");
        }
        return Result.success(result);
    }
}
