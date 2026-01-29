package com.classicsage.common.constant;

/**
 * 全局常量
 *
 * @author classicsage
 */
public final class CommonConstants {

    private CommonConstants() {}

    // ========== Redis Key 前缀 ==========
    public static final String CACHE_PREFIX = "classicsage:";
    public static final String CACHE_GRAPH = CACHE_PREFIX + "graph:";        // 图谱缓存
    public static final String CACHE_PERSON = CACHE_PREFIX + "person:";      // 人物详情缓存
    public static final String CACHE_PROFILE = CACHE_PREFIX + "profile:";    // 人物简介缓存
    public static final String CACHE_KGQA = CACHE_PREFIX + "kgqa:";          // KGQA 结果缓存
    public static final String CACHE_RAG_VOCAB = CACHE_PREFIX + "rag:vocab:";    // RAG 词汇表
    public static final String CACHE_RAG_STATUS = CACHE_PREFIX + "rag:status:";  // RAG 状态
    public static final String CACHE_AGENT = CACHE_PREFIX + "agent:";        // Agent 结果缓存
    public static final String CACHE_REPORT = CACHE_PREFIX + "report:";      // 报告缓存
    public static final String CACHE_TEXT2SQL = CACHE_PREFIX + "text2sql:";  // Text2SQL 结果缓存
    public static final String CACHE_RATE_LIMIT = CACHE_PREFIX + "ratelimit:";   // 限流计数

    // ========== Redisson 锁前缀 ==========
    public static final String LOCK_PREFIX = "lock:classicsage:";
    public static final String LOCK_RAG_BUILD = LOCK_PREFIX + "rag:build:";
    public static final String LOCK_AGENT_TASK = LOCK_PREFIX + "agent:task:";
    public static final String LOCK_KG_IMPORT = LOCK_PREFIX + "kg:import:";

    // ========== 缓存 TTL（秒） ==========
    public static final long TTL_GRAPH = 60L * 30;            // 30 分钟
    public static final long TTL_PERSON = 60L * 60;            // 1 小时
    public static final long TTL_PROFILE = 60L * 60;           // 1 小时
    public static final long TTL_KGQA = 60L * 10;              // 10 分钟
    public static final long TTL_RAG_VOCAB = 60L * 60 * 12;    // 12 小时
    public static final long TTL_AGENT = 60L * 30;             // 30 分钟
    public static final long TTL_REPORT = 60L * 60;            // 1 小时

    // ========== 业务限制 ==========
    public static final int MIN_TEXT_LENGTH = 50;
    public static final int MAX_FILE_SIZE_MB = 50;
    public static final int RAG_TOP_K_MAX = 20;
    public static final int RELATION_BATCH_SIZE = 200;

    // ========== HTTP Header ==========
    public static final String HEADER_CONTENT_DISPOSITION = "Content-Disposition";

    // ========== 业务前缀 ==========
    public static final String DIY_BOOK_PREFIX = "diy:";
}
