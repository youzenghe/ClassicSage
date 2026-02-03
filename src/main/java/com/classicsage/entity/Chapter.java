package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 章节表
 *
 * <p>四大名著的章节内容，便于前端章节查看页使用。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_chapter")
public class Chapter extends BaseEntity {

    /**
     * 书籍编码
     */
    private String bookCode;

    /**
     * 章节序号
     */
    private Integer chapterNo;

    /**
     * 章节标题
     */
    private String title;

    /**
     * 章节摘要
     */
    private String summary;

    /**
     * 章节正文
     */
    private String content;

    /**
     * 出场人物列表（逗号分隔，便于前端高亮）
     */
    private String characters;
}
