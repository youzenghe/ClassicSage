package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.engine.Text2SqlEngine;
import com.classicsage.service.KgqaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 集成状态 + Text2SQL 调试接口控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
public class IntegrationController {

    private final KgqaService kgqaService;
    private final Text2SqlEngine text2SqlEngine;

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> body = new HashMap<>();
        body.put("provider", "text2sql");
        body.put("backend", "MySQL");
        body.put("neo4j_role", "辅助：图可视化 + 多跳遍历");
        return Result.success(body);
    }

    /**
     * Text2SQL 预览（不执行 SQL，仅返回生成结果）
     */
    @PostMapping("/text2sql/preview")
    public Result<Map<String, Object>> previewSql(@RequestBody Map<String, String> body) {
        String question = body.getOrDefault("question", "");
        String bookCode = body.getOrDefault("bookCode", "DIY");
        String sql = kgqaService.previewSql(question, bookCode);
        Map<String, Object> result = new HashMap<>();
        result.put("question", question);
        result.put("bookCode", bookCode);
        result.put("sql", sql);
        return Result.success(result);
    }
}
