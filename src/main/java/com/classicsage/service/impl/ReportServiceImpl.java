package com.classicsage.service.impl;

import com.alibaba.fastjson2.JSON;
import com.classicsage.dto.response.GraphAnalysisDto;
import com.classicsage.entity.Report;
import com.classicsage.mapper.ReportMapper;
import com.classicsage.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 报告服务实现（含 Markdown/TXT/DOCX 三种导出格式）
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;

    private static final DateTimeFormatter TIMESTAMP_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Report createReport(String ownerKey, String title, String contentMd, String aiAnalysis, String statsJson) {
        Report report = new Report()
                .setUuid(UUID.randomUUID().toString().replace("-", "").substring(0, 16))
                .setOwnerKey(ownerKey)
                .setTitle(title)
                .setReportType("GRAPH_ANALYSIS")
                .setContentMd(contentMd)
                .setAiAnalysis(aiAnalysis)
                .setStatsSnapshot(statsJson);
        reportMapper.insert(report);
        return report;
    }

    // ============================================================
    // Markdown 导出
    // ============================================================

    @Override
    public byte[] exportAsMarkdown(GraphAnalysisDto analysis, String aiReport) throws IOException {
        StringBuilder sb = new StringBuilder();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);

        sb.append("# AI 智能分析报告\n\n");
        sb.append("> 生成时间: ").append(timestamp).append("\n\n");
        sb.append("---\n\n");

        Map<String, Object> stats = analysis.getBasicStats();
        sb.append("## 一、基础数据统计\n\n");
        if (stats != null) {
            sb.append("- **人物总数**: ").append(stats.getOrDefault("node_count", 0)).append(" 人\n");
            sb.append("- **关系总数**: ").append(stats.getOrDefault("link_count", 0)).append(" 条\n");
            sb.append("- **阵营数量**: ").append(stats.getOrDefault("category_count", 0)).append(" 个\n");
            Object density = stats.getOrDefault("network_density", 0);
            sb.append("- **网络密度**: ").append(density).append("\n");
            sb.append("- **平均关系数**: ").append(stats.getOrDefault("avg_degree", 0)).append("\n\n");
        }

        sb.append("## 二、核心人物排名\n\n");
        sb.append("| 排名 | 人物 | 阵营 | 关系数 |\n");
        sb.append("|:----:|:----:|:----:|:------:|\n");
        if (analysis.getKeyCharacters() != null) {
            int rank = 1;
            for (Map<String, Object> c : analysis.getKeyCharacters()) {
                sb.append("| ").append(rank++).append(" | ")
                        .append(c.getOrDefault("name", "")).append(" | ")
                        .append(c.getOrDefault("category", "")).append(" | ")
                        .append(c.getOrDefault("degree", 0)).append(" |\n");
            }
        }
        sb.append("\n");

        sb.append("## 三、阵营分布\n\n");
        if (analysis.getCategoryStats() != null) {
            for (Map<String, Object> c : analysis.getCategoryStats()) {
                sb.append("- **").append(c.get("name")).append("**: ")
                        .append(c.get("count")).append(" 人 (")
                        .append(c.get("percentage")).append("%)\n");
            }
        }
        sb.append("\n");

        sb.append("## 四、关系类型统计\n\n");
        if (analysis.getRelationStats() != null) {
            for (Map<String, Object> r : analysis.getRelationStats()) {
                sb.append("- ").append(r.get("relation")).append(": ").append(r.get("count")).append(" 次\n");
            }
        }
        sb.append("\n");

        if (aiReport != null && !aiReport.isBlank()) {
            sb.append("## 五、AI 深度分析\n\n").append(aiReport).append("\n\n");
        }

        sb.append("---\n\n*本报告由 classicsage-platform 自动生成*\n");
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    // ============================================================
    // TXT 导出
    // ============================================================

    @Override
    public byte[] exportAsText(GraphAnalysisDto analysis, String aiReport) throws IOException {
        StringBuilder sb = new StringBuilder();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);
        String divider = "=".repeat(50);
        String subDiv = "-".repeat(50);

        sb.append(divider).append('\n');
        sb.append("AI 智能分析报告\n");
        sb.append(divider).append('\n');
        sb.append("生成时间: ").append(timestamp).append("\n\n");

        sb.append(subDiv).append('\n').append("一、基础数据统计\n").append(subDiv).append('\n');
        Map<String, Object> stats = analysis.getBasicStats();
        if (stats != null) {
            sb.append("  人物总数: ").append(stats.getOrDefault("node_count", 0)).append(" 人\n");
            sb.append("  关系总数: ").append(stats.getOrDefault("link_count", 0)).append(" 条\n");
            sb.append("  阵营数量: ").append(stats.getOrDefault("category_count", 0)).append(" 个\n");
            sb.append("  网络密度: ").append(stats.getOrDefault("network_density", 0)).append('\n');
            sb.append("  平均关系数: ").append(stats.getOrDefault("avg_degree", 0)).append('\n');
        }
        sb.append('\n');

        sb.append(subDiv).append('\n').append("二、核心人物排名\n").append(subDiv).append('\n');
        if (analysis.getKeyCharacters() != null) {
            int rank = 1;
            for (Map<String, Object> c : analysis.getKeyCharacters()) {
                sb.append("  ").append(rank++).append(". ")
                        .append(c.getOrDefault("name", "")).append(" | 阵营: ")
                        .append(c.getOrDefault("category", "")).append(" | 关系数: ")
                        .append(c.getOrDefault("degree", 0)).append('\n');
            }
        }
        sb.append('\n');

        sb.append(subDiv).append('\n').append("三、阵营分布\n").append(subDiv).append('\n');
        if (analysis.getCategoryStats() != null) {
            for (Map<String, Object> c : analysis.getCategoryStats()) {
                sb.append("  ").append(c.get("name")).append(": ")
                        .append(c.get("count")).append(" 人 (")
                        .append(c.get("percentage")).append("%)\n");
            }
        }
        sb.append('\n');

        sb.append(subDiv).append('\n').append("四、关系类型统计\n").append(subDiv).append('\n');
        if (analysis.getRelationStats() != null) {
            for (Map<String, Object> r : analysis.getRelationStats()) {
                sb.append("  ").append(r.get("relation")).append(": ").append(r.get("count")).append(" 次\n");
            }
        }
        sb.append('\n');

        if (aiReport != null && !aiReport.isBlank()) {
            sb.append(subDiv).append('\n').append("五、AI 深度分析\n").append(subDiv).append('\n');
            sb.append(aiReport.replace("**", "").replace("##", "").replace("#", "").replace("*", "")).append("\n\n");
        }

        sb.append(divider).append('\n').append("报告结束\n").append(divider).append('\n');
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    // ============================================================
    // DOCX 导出
    // ============================================================

    @Override
    public byte[] exportAsDocx(GraphAnalysisDto analysis, String aiReport) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);

            // 标题
            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("AI 智能分析报告");
            titleRun.setBold(true);
            titleRun.setFontSize(24);

            // 副标题
            XWPFParagraph subtitle = doc.createParagraph();
            subtitle.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun subRun = subtitle.createRun();
            subRun.setText("生成时间: " + timestamp);
            subRun.setFontSize(11);
            subRun.setColor("808080");

            doc.createParagraph();

            // 一、基础数据
            addHeading(doc, "一、基础数据统计");
            Map<String, Object> stats = analysis.getBasicStats();
            if (stats != null) {
                XWPFParagraph p = doc.createParagraph();
                XWPFRun r = p.createRun();
                r.setText("• 人物总数: " + stats.getOrDefault("node_count", 0) + " 人"); r.addBreak();
                r.setText("• 关系总数: " + stats.getOrDefault("link_count", 0) + " 条"); r.addBreak();
                r.setText("• 阵营数量: " + stats.getOrDefault("category_count", 0) + " 个"); r.addBreak();
                r.setText("• 网络密度: " + stats.getOrDefault("network_density", 0)); r.addBreak();
                r.setText("• 平均关系数: " + stats.getOrDefault("avg_degree", 0));
            }

            // 二、核心人物
            addHeading(doc, "二、核心人物排名");
            List<Map<String, Object>> keyChars = analysis.getKeyCharacters();
            if (keyChars != null && !keyChars.isEmpty()) {
                XWPFTable table = doc.createTable(1, 4);
                table.setWidth("100%");
                XWPFTableRow header = table.getRow(0);
                header.getCell(0).setText("排名");
                header.getCell(1).setText("人物");
                header.getCell(2).setText("阵营");
                header.getCell(3).setText("关系数");
                int rank = 1;
                for (Map<String, Object> c : keyChars) {
                    XWPFTableRow row = table.createRow();
                    row.getCell(0).setText(String.valueOf(rank++));
                    row.getCell(1).setText(String.valueOf(c.getOrDefault("name", "")));
                    row.getCell(2).setText(String.valueOf(c.getOrDefault("category", "")));
                    row.getCell(3).setText(String.valueOf(c.getOrDefault("degree", 0)));
                }
                doc.createParagraph();
            }

            // 三、阵营分布
            addHeading(doc, "三、阵营分布");
            if (analysis.getCategoryStats() != null) {
                for (Map<String, Object> c : analysis.getCategoryStats()) {
                    XWPFParagraph p = doc.createParagraph();
                    p.createRun().setText(String.format("• %s: %s 人 (%s%%)",
                            c.get("name"), c.get("count"), c.get("percentage")));
                }
            }

            // 四、关系类型
            addHeading(doc, "四、关系类型统计");
            if (analysis.getRelationStats() != null) {
                for (Map<String, Object> r : analysis.getRelationStats()) {
                    XWPFParagraph p = doc.createParagraph();
                    p.createRun().setText(String.format("• %s: %s 次", r.get("relation"), r.get("count")));
                }
            }

            // 五、AI 分析
            if (aiReport != null && !aiReport.isBlank()) {
                addHeading(doc, "五、AI 深度分析");
                String cleaned = aiReport.replace("**", "").replace("##", "").replace("#", "");
                for (String line : cleaned.split("\n")) {
                    XWPFParagraph p = doc.createParagraph();
                    p.createRun().setText(line);
                }
            }

            doc.write(out);
            return out.toByteArray();
        }
    }

    private void addHeading(XWPFDocument doc, String text) {
        XWPFParagraph h = doc.createParagraph();
        XWPFRun r = h.createRun();
        r.setText(text);
        r.setBold(true);
        r.setFontSize(16);
    }
}
