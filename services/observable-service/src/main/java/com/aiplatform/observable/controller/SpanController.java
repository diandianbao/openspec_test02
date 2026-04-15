package com.aiplatform.observable.controller;

import com.aiplatform.observable.common.PageResult;
import com.aiplatform.observable.common.Result;
import com.aiplatform.observable.dto.SpanDTO;
import com.aiplatform.observable.service.TraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Span 管理", description = "Span 相关接口")
@RestController
@RequestMapping("/api/observable/spans")
@RequiredArgsConstructor
public class SpanController {

    private final TraceService traceService;

    @Operation(summary = "获取 Span 详情", description = "获取单个 Span 的详细信息")
    @GetMapping("/{spanId}")
    public Result<SpanDTO> getSpanDetail(
            @Parameter(description = "Span ID") @PathVariable String spanId) {
        
        SpanDTO result = traceService.getSpanDetail(spanId);
        if (result == null) {
            return Result.error(404, "Span not found");
        }
        return Result.success(result);
    }
}
