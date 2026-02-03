package com.classicsage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 阵营字典表
 *
 * <p>原 Python 项目中各 *config.py 的 CA_LIST 在此表统一管理。
 *
 * @author classicsage
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_category")
public class Category extends BaseEntity {

    /**
     * 书籍编码
     */
    private String bookCode;

    /**
     * 阵营名称
     */
    private String name;

    /**
     * 阵营序号（用于前端力导图着色）
     */
    private Integer indexNo;

    /**
     * 描述
     */
    private String description;
}
