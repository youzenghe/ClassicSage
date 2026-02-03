package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 书籍表
 *
 * <p>记录系统支持的所有书籍：四大名著 + 自建图谱模板。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_book")
public class Book extends BaseEntity {

    /**
     * 书籍编码（唯一）：SHUI/HONG/SAN/XI/DIY
     */
    private String code;

    /**
     * 书籍名称
     */
    private String name;

    /**
     * 作者
     */
    private String author;

    /**
     * 简介
     */
    private String description;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 是否启用（0/1）
     */
    private Integer enabled;
}
