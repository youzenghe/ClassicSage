package com.classicsage.common.enums;

import lombok.Getter;

/**
 * Multi-Agent 类型枚举
 *
 * <p>对应原 Python 系统中 MultiAgentSystem.agent_prompts 的 4 个 Agent。
 *
 * @author classicsage
 */
@Getter
public enum AgentType {

    READER("reader", "阅读理解 Agent", "📖", "负责深度阅读原文，提取关键情节和证据"),
    EXTRACTOR("extractor", "知识抽取 Agent", "🔍", "负责从知识图谱中提取人物关系"),
    REASONER("reasoner", "推理分析 Agent", "🧠", "负责深度推理和因果分析"),
    WRITER("writer", "报告生成 Agent", "✍️", "负责整合信息生成最终报告");

    private final String code;
    private final String name;
    private final String icon;
    private final String description;

    AgentType(String code, String name, String icon, String description) {
        this.code = code;
        this.name = name;
        this.icon = icon;
        this.description = description;
    }

    public static AgentType of(String code) {
        if (code == null) {
            return null;
        }
        for (AgentType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
