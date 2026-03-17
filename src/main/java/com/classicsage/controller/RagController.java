package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.dto.response.RagSearchHit;
import com.classicsage.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RAG 检索控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    @GetMapping("/{ownerKey}/status")
    public Result<Map<String, Object>> status(@PathVariable("ownerKey") String ownerKey) {
        Map<String, Object> body = new HashMap<>();
        body.put("ready", ragService.isReady(ownerKey));
        body.put("ownerKey", ownerKey);
        return Result.success(body);
    }

    @GetMapping("/{ownerKey}/search")
    public Result<List<RagSearchHit>> search(@PathVariable("ownerKey") String ownerKey,
                                             @RequestParam("q") String query,
                                             @RequestParam(value = "topK", defaultValue = "5") Integer topK) {
        return Result.success(ragService.search(ownerKey, query, topK));
    }

    @PostMapping("/{ownerKey}/build")
    public Result<Integer> build(@PathVariable("ownerKey") String ownerKey,
                                 @RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        String source = body.getOrDefault("source", "manual");
        int chunks = ragService.buildIndexSync(ownerKey, text, source);
        return Result.success("构建完成", chunks);
    }

    @DeleteMapping("/{ownerKey}")
    public Result<Void> evict(@PathVariable("ownerKey") String ownerKey) {
        ragService.evict(ownerKey);
        return Result.success();
    }
}
