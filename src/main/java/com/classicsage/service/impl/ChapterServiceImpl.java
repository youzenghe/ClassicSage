package com.classicsage.service.impl;

import com.classicsage.entity.Chapter;
import com.classicsage.mapper.ChapterMapper;
import com.classicsage.service.ChapterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 章节服务实现
 *
 * @author classicsage
 */
@Service
@RequiredArgsConstructor
public class ChapterServiceImpl implements ChapterService {

    private final ChapterMapper chapterMapper;

    @Override
    public List<Chapter> listMeta(String bookCode) {
        return chapterMapper.listMetaByBook(bookCode);
    }

    @Override
    public Chapter getDetail(String bookCode, Integer chapterNo) {
        if (chapterNo == null) {
            return null;
        }
        return chapterMapper.selectByBookAndNo(bookCode, chapterNo);
    }
}
