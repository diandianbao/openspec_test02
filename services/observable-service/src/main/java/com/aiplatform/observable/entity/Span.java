package com.aiplatform.observable.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("span")
public class Span {

    @TableId(type = IdType.ASSIGN_ID)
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
    
    private LocalDateTime createdAt;
}
