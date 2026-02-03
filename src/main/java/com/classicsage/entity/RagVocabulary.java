package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * RAG 词汇表（TF-IDF 索引）
 *
 * <p>原 Python 系统中 RAGStore.vocabulary 与 RAGStore.idf 字段持久化。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_rag_vocabulary")
public class RagVocabulary extends BaseEntity {

    /**
     * 归属 DIY 图谱 UUID（或书籍编码）
     */
    private String ownerKey;

    /**
     * 词项
     */
    private String term;

    /**
     * 词项在词汇表中的下标
     */
    private Integer termIndex;

    /**
     * 文档频率
     */
    private Integer docFrequency;

    /**
     * IDF 值
     */
    private Double idf;
}
