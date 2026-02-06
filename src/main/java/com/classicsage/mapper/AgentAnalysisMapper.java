package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.AgentAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Multi-Agent 分析记录 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface AgentAnalysisMapper extends BaseMapper<AgentAnalysis> {

    @Select("SELECT * FROM t_agent_analysis WHERE uuid = #{uuid} AND deleted = 0 LIMIT 1")
    AgentAnalysis selectByUuid(@Param("uuid") String uuid);
}
