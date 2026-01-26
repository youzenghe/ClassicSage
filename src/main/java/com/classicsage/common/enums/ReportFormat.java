package com.classicsage.common.enums;

import lombok.Getter;

/**
 * 报告导出格式
 *
 * @author classicsage
 */
@Getter
public enum ReportFormat {

    MD("md", "text/markdown; charset=utf-8", ".md"),
    TXT("txt", "text/plain; charset=utf-8", ".txt"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx");

    private final String code;
    private final String contentType;
    private final String extension;

    ReportFormat(String code, String contentType, String extension) {
        this.code = code;
        this.contentType = contentType;
        this.extension = extension;
    }

    public static ReportFormat of(String code) {
        if (code == null) {
            return MD;
        }
        for (ReportFormat format : values()) {
            if (format.code.equalsIgnoreCase(code)) {
                return format;
            }
        }
        return MD;
    }
}
