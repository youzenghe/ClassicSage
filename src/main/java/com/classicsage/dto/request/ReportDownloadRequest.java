package com.classicsage.dto.request;

import lombok.Data;

import java.util.Map;

/**
 * 报告下载请求
 *
 * @author classicsage
 */
@Data
public class ReportDownloadRequest {
    /** 格式：md / txt / docx */
    private String format = "md";

    /** 分析快照（可由前端传入，避免重新计算） */
    private Map<String, Object> analysis;

    /** AI 报告文本 */
    private String aiReport;

    /** 报告归属 */
    private String ownerKey;
}
