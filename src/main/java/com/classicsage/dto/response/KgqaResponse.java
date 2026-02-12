package com.classicsage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * KGQA 问答响应
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KgqaResponse implements Serializable {
    /** 是否成功 */
    private boolean success;
    /** 用户问题 */
    private String question;
    /** 引擎类型 */
    private String provider;
    /** 命中的图谱数据 */
    private GraphData graph;
    /** AI 生成的自然语言回答 */
    private String aiAnswer;
    /** 命中数 */
    private Integer hitCount;
    /** 生成的 SQL */
    private String generatedSql;
    /** 错误信息 */
    private String error;
    /** RAG 检索结果（DIY 场景） */
    private List<RagSearchHit> ragHits;
}
