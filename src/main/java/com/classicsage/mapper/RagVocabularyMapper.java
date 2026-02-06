package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.RagVocabulary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * RAG 词汇表 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface RagVocabularyMapper extends BaseMapper<RagVocabulary> {

    @Select("SELECT * FROM t_rag_vocabulary WHERE owner_key = #{ownerKey} AND deleted = 0")
    List<RagVocabulary> listByOwner(@Param("ownerKey") String ownerKey);
}
