package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Relation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 关系 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface RelationMapper extends BaseMapper<Relation> {

    /**
     * 列出书籍下所有关系
     */
    @Select("SELECT * FROM t_relation WHERE book_code = #{bookCode} AND deleted = 0")
    List<Relation> listByBook(@Param("bookCode") String bookCode);

    /**
     * 列出 DIY 图谱下所有关系
     */
    @Select("SELECT * FROM t_relation WHERE diy_uuid = #{uuid} AND deleted = 0")
    List<Relation> listByDiyUuid(@Param("uuid") String uuid);

    /**
     * 查某人的所有出向关系（A 是 X 的某关系）
     */
    @Select("SELECT * FROM t_relation WHERE book_code = #{bookCode} AND source_name = #{name} AND deleted = 0")
    List<Relation> listOutgoing(@Param("bookCode") String bookCode, @Param("name") String name);

    /**
     * 查某人的所有入向关系（X 是 A 的某关系）
     */
    @Select("SELECT * FROM t_relation WHERE book_code = #{bookCode} AND target_name = #{name} AND deleted = 0")
    List<Relation> listIncoming(@Param("bookCode") String bookCode, @Param("name") String name);

    /**
     * 查与某人有关的所有关系（双向）
     */
    @Select("SELECT * FROM t_relation WHERE book_code = #{bookCode} AND (source_name = #{name} OR target_name = #{name}) AND deleted = 0")
    List<Relation> listRelatedTo(@Param("bookCode") String bookCode, @Param("name") String name);

    /**
     * 关系类型频率统计（用于词云/眼球图）
     */
    @Select("SELECT relation_type AS relationType, COUNT(*) AS cnt FROM t_relation " +
            "WHERE book_code = #{bookCode} AND deleted = 0 " +
            "GROUP BY relation_type ORDER BY cnt DESC LIMIT 50")
    List<java.util.Map<String, Object>> countByRelationType(@Param("bookCode") String bookCode);
}
