package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.RelationSynonym;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 关系同义词 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface RelationSynonymMapper extends BaseMapper<RelationSynonym> {

    /**
     * 列出书籍专属 + 全局通用的同义词
     */
    @Select("SELECT * FROM t_relation_synonym WHERE (book_code = #{bookCode} OR book_code IS NULL) AND deleted = 0")
    List<RelationSynonym> listByBookOrGlobal(@Param("bookCode") String bookCode);

    /**
     * 全局通用同义词
     */
    @Select("SELECT * FROM t_relation_synonym WHERE book_code IS NULL AND deleted = 0")
    List<RelationSynonym> listGlobal();
}
