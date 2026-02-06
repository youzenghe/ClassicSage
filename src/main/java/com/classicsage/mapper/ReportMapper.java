package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 报告 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {

    @Select("SELECT * FROM t_report WHERE uuid = #{uuid} AND deleted = 0 LIMIT 1")
    Report selectByUuid(@Param("uuid") String uuid);
}
