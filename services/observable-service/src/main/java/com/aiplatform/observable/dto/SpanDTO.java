package com.aiplatform.observable.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SpanDTO {

    private Long id;
    
    private String traceId;
    
    private String spanId;
    
    private String parentSpanId;
    
    private String type;
    
    private String name;
    
    private String input;
    
    private String output;
    
    private Integer tokenInput;
    
    private Integer tokenOutput;
    
    private Long latencyMs;
    
    private String status;
    
    private String errorMessage;
    
    private Object metadata;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime endedAt;
    
    private List<SpanDTO> children;
}
