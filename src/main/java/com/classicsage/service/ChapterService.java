package com.classicsage.service;

import com.classicsage.entity.Chapter;

import java.util.List;

/**
 * 章节服务
 *
 * @author classicsage
 */
public interface ChapterService {

    /**
     * 列出某书籍的章节元数据（不含正文）
     */
    List<Chapter> listMeta(String bookCode);

    /**
     * 获取章节详情（含正文）
     */
    Chapter getDetail(String bookCode, Integer chapterNo);
}
