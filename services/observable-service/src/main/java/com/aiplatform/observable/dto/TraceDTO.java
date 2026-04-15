package com.aiplatform.observable.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TraceDTO {

    private Long id;
    
    private String traceId;
    
    private String appName;
    
    private String input;
    
    private String output;
    
    private Integer tokenInput;
    
    private Integer tokenOutput;
    
    private Long totalLatencyMs;
    
    private String status;
    
    private String errorMessage;
    
    private Object metadata;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime endedAt;
}
