package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 报告记录
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_report")
public class Report extends BaseEntity {

    /**
     * 业务唯一 ID
     */
    private String uuid;

    /**
     * 归属 ownerKey（书籍编码 / DIY uuid）
     */
    private String ownerKey;

    /**
     * 报告标题
     */
    private String title;

    /**
     * 报告类型：GRAPH_ANALYSIS / AGENT_ANALYSIS
     */
    private String reportType;

    /**
     * 报告 Markdown 内容
     */
    private String contentMd;

    /**
     * AI 深度分析片段
     */
    private String aiAnalysis;

    /**
     * 统计数据 JSON 快照
     */
    private String statsSnapshot;
}
