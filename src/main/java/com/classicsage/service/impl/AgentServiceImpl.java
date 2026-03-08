package com.classicsage.service.impl;

import com.classicsage.common.constant.CommonConstants;
import com.classicsage.dto.response.AgentResultDto;
import com.classicsage.dto.response.GraphData;
import com.classicsage.engine.MultiAgentEngine;
import com.classicsage.engine.RagEngine;
import com.classicsage.entity.AgentAnalysis;
import com.classicsage.mapper.AgentAnalysisMapper;
import com.classicsage.service.AgentService;
import com.classicsage.service.KgqaService;
import com.classicsage.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Multi-Agent 服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentServiceImpl implements AgentService {

    private final MultiAgentEngine multiAgentEngine;
    private final RagService ragService;
    private final KgqaService kgqaService;
    private final AgentAnalysisMapper agentAnalysisMapper;
    private final RedissonClient redissonClient;

    @Override
    public List<AgentResultDto> analyze(String question, String ownerKey) {
        String lockKey = CommonConstants.LOCK_AGENT_TASK + md5(question + ownerKey);
        RLock lock = redissonClient.getLock(lockKey);
        long start = System.currentTimeMillis();

        try {
            boolean acquired = lock.tryLock(2, 300, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("[Agent] 同样问题正在分析中，跳过 question={}", question);
                throw new RuntimeException("同样的分析任务正在执行，请稍后再试");
            }

            // 1. 准备 RAG 上下文
            List<RagEngine.SearchHit> ragHits = ragService.isReady(ownerKey)
                    ? toEngineHits(ragService.search(ownerKey, question, 5))
                    : List.of();

            // 2. 准备图谱上下文（基于 Text2SQL）
            GraphData kgData = kgqaService.answer(question, ownerKey, null).getGraph();

            // 3. 调用引擎
            List<AgentResultDto> results = multiAgentEngine.analyze(question, ragHits, kgData);

            // 4. 落表
            saveToDb(question, ownerKey, results, System.currentTimeMillis() - start, "SUCCESS");

            return results;
        } catch (Exception e) {
            log.error("[Agent] 分析失败 question={}, msg={}", question, e.getMessage());
            throw new RuntimeException("Agent 分析失败: " + e.getMessage(), e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public Flux<AgentResultDto> analyzeStream(String question, String ownerKey) {
        List<RagEngine.SearchHit> ragHits = ragService.isReady(ownerKey)
                ? toEngineHits(ragService.search(ownerKey, question, 5))
                : List.of();
        GraphData kgData = kgqaService.answer(question, ownerKey, null).getGraph();
        return multiAgentEngine.analyzeStream(question, ragHits, kgData);
    }

    private List<RagEngine.SearchHit> toEngineHits(List<com.classicsage.dto.response.RagSearchHit> dtos) {
        // 将 DTO 转回引擎使用的 SearchHit
        return dtos.stream()
                .map(d -> {
                    RagEngine.SearchHit h = new RagEngine.SearchHit(d.getChunkIndex(), d.getText(), d.getScore());
                    h.setRank(d.getRank());
                    return h;
                })
                .collect(Collectors.toList());
    }

    private void saveToDb(String question, String ownerKey, List<AgentResultDto> results, long elapsed, String status) {
        try {
            String[] outs = new String[4];
            for (int i = 0; i < results.size() && i < 4; i++) {
                outs[i] = results.get(i).getResult();
            }
            agentAnalysisMapper.insert(new AgentAnalysis()
                    .setUuid(UUID.randomUUID().toString().replace("-", "").substring(0, 16))
                    .setOwnerKey(ownerKey)
                    .setQuestion(question)
                    .setReaderOutput(outs[0])
                    .setExtractorOutput(outs[1])
                    .setReasonerOutput(outs[2])
                    .setWriterOutput(outs[3])
                    .setElapsedMs(elapsed)
                    .setStatus(status));
        } catch (Exception e) {
            log.warn("[Agent] 保存分析记录失败: {}", e.getMessage());
        }
    }

    private static String md5(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString().substring(0, 16);
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }
}
