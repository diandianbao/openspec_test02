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

@Tag(name = "Observations", description = "Observations 相关接口")
@RestController
@RequestMapping("/api/observable/observations")
@RequiredArgsConstructor
public class ObservationsController {

    private final TraceService traceService;

    @Operation(summary = "获取 Observations 列表", description = "分页获取 Observations 列表，支持按类型过滤")
    @GetMapping
    public Result<PageResult<SpanDTO>> listObservations(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize,
            @Parameter(description = "Span 类型") @RequestParam(required = false) String type) {
        
        PageResult<SpanDTO> result = traceService.listObservations(pageNum, pageSize, type);
        return Result.success(result);
    }
}
