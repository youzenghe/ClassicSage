package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Multi-Agent 分析记录
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_agent_analysis")
public class AgentAnalysis extends BaseEntity {

    /**
     * 业务唯一 ID
     */
    private String uuid;

    /**
     * 书籍编码 / DIY uuid
     */
    private String ownerKey;

    /**
     * 用户问题
     */
    private String question;

    /**
     * 阅读 Agent 输出
     */
    private String readerOutput;

    /**
     * 抽取 Agent 输出
     */
    private String extractorOutput;

    /**
     * 推理 Agent 输出
     */
    private String reasonerOutput;

    /**
     * 撰写 Agent 输出
     */
    private String writerOutput;

    /**
     * 总耗时毫秒
     */
    private Long elapsedMs;

    /**
     * 状态：PENDING / RUNNING / SUCCESS / FAILED
     */
    private String status;
}
