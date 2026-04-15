package com.aiplatform.observable.mapper;

import com.aiplatform.observable.entity.Span;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SpanMapper extends BaseMapper<Span> {

    @Select("SELECT * FROM span WHERE trace_id = #{traceId} ORDER BY started_at ASC")
    List<Span> selectByTraceId(@Param("traceId") String traceId);

    @Select("SELECT * FROM span WHERE span_id = #{spanId}")
    Span selectBySpanId(@Param("spanId") String spanId);

    @Select("SELECT * FROM span WHERE type = #{type} ORDER BY started_at DESC LIMIT #{limit}")
    List<Span> selectByType(@Param("type") String type, @Param("limit") int limit);
}
