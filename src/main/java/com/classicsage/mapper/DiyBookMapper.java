package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.DiyBook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * DIY 图谱 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface DiyBookMapper extends BaseMapper<DiyBook> {

    @Select("SELECT * FROM t_diy_book WHERE uuid = #{uuid} AND deleted = 0 LIMIT 1")
    DiyBook selectByUuid(@Param("uuid") String uuid);

    @Select("SELECT * FROM t_diy_book WHERE book_name = #{bookName} AND deleted = 0 ORDER BY id DESC LIMIT 1")
    DiyBook selectLatestByBookName(@Param("bookName") String bookName);
}
