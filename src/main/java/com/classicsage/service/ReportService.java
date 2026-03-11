package com.classicsage.service;

import com.classicsage.dto.response.GraphAnalysisDto;
import com.classicsage.entity.Report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * 报告服务（生成 + 导出）
 *
 * @author classicsage
 */
public interface ReportService {

    /**
     * 创建报告记录
     */
    Report createReport(String ownerKey, String title, String contentMd, String aiAnalysis, String statsJson);

    /**
     * 导出 Markdown 格式
     */
    byte[] exportAsMarkdown(GraphAnalysisDto analysis, String aiReport) throws IOException;

    /**
     * 导出 TXT 格式
     */
    byte[] exportAsText(GraphAnalysisDto analysis, String aiReport) throws IOException;

    /**
     * 导出 DOCX 格式（Apache POI）
     */
    byte[] exportAsDocx(GraphAnalysisDto analysis, String aiReport) throws IOException;
}
