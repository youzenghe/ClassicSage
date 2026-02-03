package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * RAG 文本分块表
 *
 * <p>原 Python 系统中 RAGStore.chunks 字段持久化。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_rag_chunk")
public class RagChunk extends BaseEntity {

    /**
     * 归属 DIY 图谱 UUID（或书籍编码）
     */
    private String ownerKey;

    /**
     * 在原始文本中的分块序号
     */
    private Integer chunkIndex;

    /**
     * 分块内容
     */
    private String content;

    /**
     * 来源标识（文件名/书名/缓存）
     */
    private String source;
}
