package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 关系同义词字典表
 *
 * <p>原 Python 项目中各 *config.py 的 similar_words 在此表统一管理。
 * 例如：哥哥 -> 兄弟、老婆 -> 妻、爸爸 -> 父亲
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_relation_synonym")
public class RelationSynonym extends BaseEntity {

    /**
     * 书籍编码（NULL 表示全局通用）
     */
    private String bookCode;

    /**
     * 同义词
     */
    private String synonym;

    /**
     * 标准词
     */
    private String standard;
}
