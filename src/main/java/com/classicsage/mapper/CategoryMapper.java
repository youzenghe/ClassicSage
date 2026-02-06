package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 阵营字典 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 列出某书籍的所有阵营
     */
    @Select("SELECT * FROM t_category WHERE book_code = #{bookCode} AND deleted = 0 ORDER BY index_no ASC")
    List<Category> listByBook(@Param("bookCode") String bookCode);
}
