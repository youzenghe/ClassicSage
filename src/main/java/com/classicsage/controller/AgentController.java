package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.dto.request.AgentAnalyzeRequest;
import com.classicsage.dto.response.AgentResultDto;
import com.classicsage.service.AgentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Multi-Agent 分析控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * 同步执行 4 Agent 协作（一次性返回所有结果）
     */
    @PostMapping("/analyze")
    public Result<List<AgentResultDto>> analyze(@RequestBody @Valid AgentAnalyzeRequest req) {
        return Result.success(agentService.analyze(req.getQuestion(), req.getOwnerKey()));
    }

    /**
     * 流式执行 4 Agent 协作（逐个 Agent 推送结果，SSE 协议）
     */
    @PostMapping(value = "/analyze/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AgentResultDto> analyzeStream(@RequestBody @Valid AgentAnalyzeRequest req) {
        return agentService.analyzeStream(req.getQuestion(), req.getOwnerKey());
    }
}
