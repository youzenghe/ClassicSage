package com.classicsage.service.impl;

import com.classicsage.common.constant.CommonConstants;
import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.ResultCode;
import com.classicsage.dto.response.RagSearchHit;
import com.classicsage.engine.RagEngine;
import com.classicsage.mq.producer.RagBuildProducer;
import com.classicsage.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * RAG 服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagServiceImpl implements RagService {

    private final RagEngine ragEngine;
    private final RedissonClient redissonClient;
    private final RagBuildProducer ragBuildProducer;

    @Override
    public void buildIndexAsync(String ownerKey, String text, String source) {
        ragBuildProducer.send(ownerKey, text, source);
    }

    @Override
    public int buildIndexSync(String ownerKey, String text, String source) {
        String lockKey = CommonConstants.LOCK_RAG_BUILD + ownerKey;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(5, 600, TimeUnit.SECONDS);
            if (!acquired) {
                throw new BizException(ResultCode.RAG_BUILD_FAIL, "已有 RAG 构建任务在运行，请稍后再试");
            }
            return ragEngine.buildIndex(ownerKey, text, source);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(ResultCode.RAG_BUILD_FAIL, "构建被中断");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public boolean isReady(String ownerKey) {
        return ragEngine.isIndexReady(ownerKey);
    }

    @Override
    public List<RagSearchHit> search(String ownerKey, String query, int topK) {
        List<RagEngine.SearchHit> hits = ragEngine.search(ownerKey, query, topK);
        return hits.stream()
                .map(h -> RagSearchHit.builder()
                        .rank(h.getRank())
                        .chunkIndex(h.getChunkIndex())
                        .text(h.getText())
                        .score(h.getScore())
                        .build())
                .toList();
    }

    @Override
    public void evict(String ownerKey) {
        ragEngine.cleanIndex(ownerKey);
    }
}
