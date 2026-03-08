package com.classicsage.service;

import com.classicsage.dto.response.AgentResultDto;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Multi-Agent 协作服务
 *
 * @author classicsage
 */
public interface AgentService {

    /**
     * 同步执行 4 Agent 协作（一次性返回 4 个结果）
     */
    List<AgentResultDto> analyze(String question, String ownerKey);

    /**
     * 流式执行 4 Agent 协作（每完成一个推一个）
     */
    Flux<AgentResultDto> analyzeStream(String question, String ownerKey);
}
