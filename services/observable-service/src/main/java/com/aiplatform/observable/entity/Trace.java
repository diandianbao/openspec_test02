package com.aiplatform.observable.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("trace")
public class Trace {

    @TableId(type = IdType.ASSIGN_ID)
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
    
    private LocalDateTime createdAt;
}
