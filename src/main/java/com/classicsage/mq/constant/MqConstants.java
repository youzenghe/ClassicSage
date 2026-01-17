package com.classicsage.mq.constant;

/**
 * RabbitMQ 队列/交换机/路由键 常量
 *
 * @author classicsage
 */
public final class MqConstants {

    private MqConstants() {}

    // ========== 业务交换机 ==========
    public static final String EXCHANGE_BUSINESS = "classicsage.business.exchange";

    // ========== 死信交换机 ==========
    public static final String EXCHANGE_DLX = "classicsage.dlx.exchange";

    // ========== 业务队列 ==========
    public static final String QUEUE_KG_IMPORT = "classicsage.kg.import.queue";
    public static final String QUEUE_RAG_BUILD = "classicsage.rag.build.queue";
    public static final String QUEUE_AGENT_ANALYZE = "classicsage.agent.analyze.queue";
    public static final String QUEUE_REPORT_GENERATE = "classicsage.report.generate.queue";
    public static final String QUEUE_DEEPSEEK_RELATION = "classicsage.deepseek.relation.queue";

    // ========== 死信队列 ==========
    public static final String QUEUE_DLX = "classicsage.dlx.queue";

    // ========== 业务路由键 ==========
    public static final String ROUTING_KEY_KG_IMPORT = "kg.import";
    public static final String ROUTING_KEY_RAG_BUILD = "rag.build";
    public static final String ROUTING_KEY_AGENT_ANALYZE = "agent.analyze";
    public static final String ROUTING_KEY_REPORT_GENERATE = "report.generate";
    public static final String ROUTING_KEY_DEEPSEEK_RELATION = "deepseek.relation";
    public static final String ROUTING_KEY_DLX = "dlx";
}
