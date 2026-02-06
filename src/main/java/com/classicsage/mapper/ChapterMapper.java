package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Chapter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 章节 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface ChapterMapper extends BaseMapper<Chapter> {

    @Select("SELECT id, book_code, chapter_no, title, summary FROM t_chapter " +
            "WHERE book_code = #{bookCode} AND deleted = 0 ORDER BY chapter_no ASC")
    List<Chapter> listMetaByBook(@Param("bookCode") String bookCode);

    @Select("SELECT * FROM t_chapter WHERE book_code = #{bookCode} AND chapter_no = #{chapterNo} AND deleted = 0 LIMIT 1")
    Chapter selectByBookAndNo(@Param("bookCode") String bookCode, @Param("chapterNo") Integer chapterNo);
}
