package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 自建图谱元数据表（图谱 DIY 模块）
 *
 * <p>每次用户上传 TXT 或输入书名生成关系，都会创建一条记录。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_diy_book")
public class DiyBook extends BaseEntity {

    /**
     * 业务唯一 ID（UUID 短串，例如 a1b2c3d4）
     */
    private String uuid;

    /**
     * 书籍/作品名称
     */
    private String bookName;

    /**
     * 来源类型：LOCAL/NETWORK/UPLOAD
     */
    private String sourceType;

    /**
     * 处理状态：PENDING / PROCESSING / SUCCESS / FAILED
     */
    private String status;

    /**
     * 人物数量
     */
    private Integer personCount;

    /**
     * 关系数量
     */
    private Integer relationCount;

    /**
     * 原始三元组文本路径或内容摘要
     */
    private String triplesContent;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 用户标识（可选，无登录体系时为 NULL）
     */
    private String ownerKey;
}
