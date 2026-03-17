package com.classicsage.controller;

import com.classicsage.common.enums.ReportFormat;
import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.Result;
import com.classicsage.common.result.ResultCode;
import com.classicsage.dto.request.ReportDownloadRequest;
import com.classicsage.dto.response.GraphAnalysisDto;
import com.classicsage.dto.response.GraphData;
import com.classicsage.entity.Report;
import com.classicsage.service.GraphAnalysisService;
import com.classicsage.service.RelationService;
import com.classicsage.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * 图谱分析报告控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final RelationService relationService;
    private final GraphAnalysisService graphAnalysisService;
    private final ReportService reportService;

    /**
     * 获取图谱统计分析（JSON）
     */
    @GetMapping("/analyze/{ownerKey}")
    public Result<GraphAnalysisDto> analyze(@PathVariable("ownerKey") String ownerKey) {
        GraphData graph = resolveGraph(ownerKey);
        return Result.success(graphAnalysisService.analyze(graph));
    }

    /**
     * 生成 AI 深度分析报告
     */
    @PostMapping("/ai/{ownerKey}")
    public Result<Report> generateAiReport(@PathVariable("ownerKey") String ownerKey) {
        GraphData graph = resolveGraph(ownerKey);
        GraphAnalysisDto analysis = graphAnalysisService.analyze(graph);
        String aiReport = graphAnalysisService.generateAiReport(analysis);

        Report saved = reportService.createReport(
                ownerKey,
                "图谱分析报告 - " + LocalDate.now(),
                null,
                aiReport,
                com.alibaba.fastjson2.JSON.toJSONString(analysis));
        return Result.success(saved);
    }

    /**
     * 下载报告（MD/TXT/DOCX）
     */
    @PostMapping("/download")
    public ResponseEntity<byte[]> download(@RequestBody @Valid ReportDownloadRequest req) throws IOException {
        ReportFormat fmt = ReportFormat.of(req.getFormat());
        if (fmt == null) {
            throw new BizException(ResultCode.REPORT_FORMAT_NOT_SUPPORTED);
        }

        // 兼容前端直接传 analysis Map 的场景
        GraphAnalysisDto analysis = com.alibaba.fastjson2.JSON.parseObject(
                com.alibaba.fastjson2.JSON.toJSONString(req.getAnalysis()), GraphAnalysisDto.class);

        byte[] data = switch (fmt) {
            case TXT -> reportService.exportAsText(analysis, req.getAiReport());
            case DOCX -> reportService.exportAsDocx(analysis, req.getAiReport());
            default -> reportService.exportAsMarkdown(analysis, req.getAiReport());
        };

        String chineseName = "知识图谱分析报告_" + LocalDate.now() + fmt.getExtension();
        String asciiName = "report_" + LocalDate.now() + fmt.getExtension();
        String encoded = URLEncoder.encode(chineseName, StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fmt.getContentType()));
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + asciiName + "\"; filename*=UTF-8''" + encoded);

        return ResponseEntity.ok().headers(headers).body(data);
    }

    private GraphData resolveGraph(String ownerKey) {
        // ownerKey 可能是书籍编码 SHUI/HONG/... 或 DIY uuid
        if (ownerKey == null || ownerKey.isBlank()) {
            throw new BizException(ResultCode.PARAM_INVALID, "ownerKey 不能为空");
        }
        if (ownerKey.matches("^(SHUI|HONG|SAN|XI)$")) {
            return relationService.getFullGraph(ownerKey);
        }
        return relationService.getDiyGraph(ownerKey);
    }
}
