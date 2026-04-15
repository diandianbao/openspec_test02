package com.aiplatform.observable.mapper;

import com.aiplatform.observable.entity.Trace;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TraceMapper extends BaseMapper<Trace> {

    @Select("SELECT * FROM trace WHERE trace_id = #{traceId}")
    Trace selectByTraceId(@Param("traceId") String traceId);

    @Select("SELECT * FROM trace ORDER BY started_at DESC LIMIT #{limit}")
    List<Trace> selectRecent(@Param("limit") int limit);
}
