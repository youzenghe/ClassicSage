package com.classicsage.service;

import com.classicsage.dto.response.RagSearchHit;

import java.util.List;

/**
 * RAG 检索服务
 *
 * @author classicsage
 */
public interface RagService {

    /**
     * 异步构建 RAG 索引（投递到 RabbitMQ rag.build.queue）
     */
    void buildIndexAsync(String ownerKey, String text, String source);

    /**
     * 同步构建 RAG 索引（持锁，防止并发）
     */
    int buildIndexSync(String ownerKey, String text, String source);

    /**
     * 查询索引状态
     */
    boolean isReady(String ownerKey);

    /**
     * 检索 Top-K
     */
    List<RagSearchHit> search(String ownerKey, String query, int topK);

    /**
     * 清除索引
     */
    void evict(String ownerKey);
}
