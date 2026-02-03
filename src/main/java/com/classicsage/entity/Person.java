package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人物表（替代原 Neo4j Person 节点的主存储）
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_person")
public class Person extends BaseEntity {

    /**
     * 书籍编码：SHUI/HONG/SAN/XI/DIY
     */
    private String bookCode;

    /**
     * 人物姓名
     */
    private String name;

    /**
     * 阵营/分类（蜀国/魏国/吴国/天罡/地煞...）
     */
    private String category;

    /**
     * 阵营序号（用于前端 D3 力导图着色）
     */
    private Integer categoryIndex;

    /**
     * 人物简介（HTML 片段，原 baike 风格）
     */
    @TableField("profile_html")
    private String profileHtml;

    /**
     * 人物简介（纯文本，便于 LLM 摘要）
     */
    private String introduction;

    /**
     * 人物图片 URL（自建图谱可能没有）
     */
    private String imageUrl;

    /**
     * 自建图谱专属：归属 DIY 任务 UUID
     */
    private String diyUuid;
}
