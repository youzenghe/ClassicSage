package com.classicsage.common.result;

import lombok.Getter;

/**
 * 业务状态码枚举
 *
 * <p>编码规则：
 * <ul>
 *     <li>200       - 成功</li>
 *     <li>400 ~ 499 - 客户端错误（参数/权限）</li>
 *     <li>500 ~ 599 - 服务端错误（数据库/中间件/外部 API）</li>
 *     <li>1000~1999 - KGQA 业务错误</li>
 *     <li>2000~2999 - 图谱 DIY 业务错误</li>
 *     <li>3000~3999 - RAG 业务错误</li>
 *     <li>4000~4999 - Multi-Agent 业务错误</li>
 *     <li>5000~5999 - 报告业务错误</li>
 * </ul>
 *
 * @author classicsage
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // ========== 客户端错误 ==========
    PARAM_INVALID(400, "请求参数无效"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    REQUEST_TOO_FREQUENT(429, "请求过于频繁，请稍后再试"),

    // ========== 服务端错误 ==========
    SERVER_ERROR(500, "服务器内部错误"),
    DATABASE_ERROR(501, "数据库异常"),
    REDIS_ERROR(502, "缓存异常"),
    NEO4J_ERROR(503, "图数据库异常"),
    MQ_ERROR(504, "消息队列异常"),
    EXTERNAL_API_ERROR(505, "外部 API 调用失败"),

    // ========== KGQA 业务错误 ==========
    KGQA_NO_RESULT(1001, "未找到相关人物关系"),
    KGQA_INVALID_QUESTION(1002, "无法解析的问题"),
    TEXT2SQL_GENERATE_FAIL(1003, "SQL 生成失败"),
    TEXT2SQL_EXECUTE_FAIL(1004, "SQL 执行失败"),

    // ========== 图谱 DIY 业务错误 ==========
    DIY_FILE_NOT_FOUND(2001, "文件不存在"),
    DIY_FILE_INVALID(2002, "文件格式错误，请上传 TXT"),
    DIY_FILE_EMPTY(2003, "文件内容为空"),
    DIY_FILE_TOO_LARGE(2004, "文件过大"),
    DIY_BOOK_NAME_EMPTY(2005, "请输入书名"),
    DIY_RELATION_GENERATE_FAIL(2006, "关系生成失败"),

    // ========== RAG 业务错误 ==========
    RAG_INDEX_NOT_READY(3001, "RAG 索引尚未构建"),
    RAG_BUILD_FAIL(3002, "RAG 索引构建失败"),
    RAG_SEARCH_FAIL(3003, "RAG 检索失败"),

    // ========== Multi-Agent 业务错误 ==========
    AGENT_TIMEOUT(4001, "Agent 执行超时"),
    AGENT_INVALID_TYPE(4002, "未知的 Agent 类型"),
    AGENT_STREAM_INTERRUPTED(4003, "Agent 流式输出中断"),

    // ========== 报告业务错误 ==========
    REPORT_GENERATE_FAIL(5001, "报告生成失败"),
    REPORT_FORMAT_NOT_SUPPORTED(5002, "不支持的报告格式"),
    REPORT_EXPORT_FAIL(5003, "报告导出失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
