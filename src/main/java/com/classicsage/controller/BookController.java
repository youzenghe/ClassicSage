package com.classicsage.controller;

import com.classicsage.common.result.Result;
import com.classicsage.entity.Book;
import com.classicsage.mapper.BookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 书籍元数据控制器
 *
 * @author classicsage
 */
@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class BookController {

    private final BookMapper bookMapper;

    /**
     * 列出所有书籍（首页用）
     */
    @GetMapping("/list")
    public Result<List<Book>> list() {
        return Result.success(bookMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Book>()
                        .eq("enabled", 1)
                        .orderByAsc("sort_order")));
    }
}
