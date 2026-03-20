package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.mq.producer.KgImportProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统管理控制器（手动触发后台任务）
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final KgImportProducer kgImportProducer;

    /**
     * 触发 MySQL → Neo4j 图谱同步（按书籍）
     */
    @PostMapping("/sync-neo4j/{bookCode}")
    public Result<String> syncNeo4j(@PathVariable("bookCode") String bookCode) {
        kgImportProducer.sendBookSync(bookCode.toUpperCase());
        return Result.success("已投递同步任务到 RabbitMQ，请查看日志确认完成");
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("classicsage-platform is running");
    }
}
