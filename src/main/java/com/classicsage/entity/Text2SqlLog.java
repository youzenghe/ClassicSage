package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Text2SQL 调用日志
 *
 * <p>记录所有 DeepSeek 自然语言转 SQL 的调用，便于调优 Prompt。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_text2sql_log")
public class Text2SqlLog extends BaseEntity {

    /**
     * 书籍编码
     */
    private String bookCode;

    /**
     * 用户问题
     */
    private String question;

    /**
     * 生成的 SQL
     */
    private String generatedSql;

    /**
     * SQL 是否合法（0/1）
     */
    private Integer sqlValid;

    /**
     * 执行结果行数
     */
    private Integer resultRows;

    /**
     * 调用耗时（毫秒）
     */
    private Long elapsedMs;

    /**
     * 错误信息
     */
    private String errorMessage;
}
