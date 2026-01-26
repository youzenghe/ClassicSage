package com.classicsage.common.enums;

import lombok.Getter;

/**
 * 图谱 DIY 来源类型
 *
 * @author classicsage
 */
@Getter
public enum DiySourceType {

    /**
     * 本地模式：从 uploads 目录中模糊匹配文件
     */
    LOCAL("LOCAL", "本地模式"),

    /**
     * 网络模式：通过 DeepSeek 在线生成关系三元组
     */
    NETWORK("NETWORK", "网络生成"),

    /**
     * 上传模式：用户直接上传 TXT 原文，由 DeepSeek 抽取关系
     */
    UPLOAD("UPLOAD", "文件上传");

    private final String code;
    private final String description;

    DiySourceType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static DiySourceType of(String code) {
        if (code == null) {
            return null;
        }
        for (DiySourceType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
