package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.entity.Chapter;
import com.classicsage.service.ChapterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 章节控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/chapter")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping("/{bookCode}")
    public Result<List<Chapter>> listChapters(@PathVariable("bookCode") String bookCode) {
        return Result.success(chapterService.listMeta(bookCode.toUpperCase()));
    }

    @GetMapping("/{bookCode}/{chapterNo}")
    public Result<Chapter> getChapter(@PathVariable("bookCode") String bookCode,
                                      @PathVariable("chapterNo") Integer chapterNo) {
        return Result.success(chapterService.getDetail(bookCode.toUpperCase(), chapterNo));
    }
}
