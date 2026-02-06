package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.RagChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * RAG 文本分块 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface RagChunkMapper extends BaseMapper<RagChunk> {

    @Select("SELECT * FROM t_rag_chunk WHERE owner_key = #{ownerKey} AND deleted = 0 ORDER BY chunk_index ASC")
    List<RagChunk> listByOwner(@Param("ownerKey") String ownerKey);

    @Select("SELECT COUNT(*) FROM t_rag_chunk WHERE owner_key = #{ownerKey} AND deleted = 0")
    long countByOwner(@Param("ownerKey") String ownerKey);
}
