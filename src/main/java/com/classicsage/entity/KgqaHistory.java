package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * KGQA 问答历史
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_kgqa_history")
public class KgqaHistory extends BaseEntity {

    /**
     * 书籍编码
     */
    private String bookCode;

    /**
     * 用户问题
     */
    private String question;

    /**
     * 生成的 SQL（Text2SQL 路径）
     */
    private String generatedSql;

    /**
     * 命中节点数
     */
    private Integer hitCount;

    /**
     * 引擎类型：text2sql / direct
     */
    private String provider;

    /**
     * 耗时毫秒
     */
    private Long elapsedMs;

    /**
     * 是否成功（0/1）
     */
    private Integer success;

    /**
     * 错误信息
     */
    private String errorMessage;
}
