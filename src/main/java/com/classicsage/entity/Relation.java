package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 关系表（替代原 Neo4j RELATION 边的主存储）
 *
 * <p>语义：(source) -[:RELATION {type}]-> (target)
 * 表示 "source 是 target 的 type"。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_relation")
public class Relation extends BaseEntity {

    /**
     * 书籍编码
     */
    private String bookCode;

    /**
     * 源人物 ID
     */
    private Long sourceId;

    /**
     * 源人物名称（冗余，便于查询）
     */
    private String sourceName;

    /**
     * 目标人物 ID
     */
    private Long targetId;

    /**
     * 目标人物名称（冗余，便于查询）
     */
    private String targetName;

    /**
     * 关系类型（标准化后，如「兄弟」「妻」「父亲」）
     */
    private String relationType;

    /**
     * 原始关系文本（同义词归一化前）
     */
    private String relationOriginal;

    /**
     * 自建图谱专属：归属 DIY 任务 UUID
     */
    private String diyUuid;
}
