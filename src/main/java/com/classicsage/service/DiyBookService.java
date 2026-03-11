package com.classicsage.service;

import com.classicsage.entity.DiyBook;
import com.classicsage.engine.TripleParser;

import java.util.List;

/**
 * 图谱 DIY 服务
 *
 * @author classicsage
 */
public interface DiyBookService {

    /**
     * 网络生成模式：根据书名调用 DeepSeek 生成关系三元组
     */
    DiyBook generateFromBookName(String bookName, String ownerKey);

    /**
     * 上传模式：从用户提供的原文中抽取关系
     */
    DiyBook generateFromUpload(String originalText, String filename, String ownerKey);

    /**
     * 直接基于已有的三元组列表创建图谱
     */
    DiyBook saveTriples(String bookName, List<TripleParser.Triple> triples, String sourceType, String ownerKey);

    /**
     * 根据 UUID 获取
     */
    DiyBook getByUuid(String uuid);

    /**
     * 检查文件是否存在（用于前端 check_file 接口）
     */
    boolean checkExists(String bookName);
}
