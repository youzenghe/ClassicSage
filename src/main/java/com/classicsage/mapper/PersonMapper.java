package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Person;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 人物 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface PersonMapper extends BaseMapper<Person> {

    /**
     * 按书籍编码 + 人物名精确查询（用于 KGQA）
     */
    @Select("SELECT * FROM t_person WHERE book_code = #{bookCode} AND name = #{name} AND deleted = 0 LIMIT 1")
    Person selectByBookAndName(@Param("bookCode") String bookCode, @Param("name") String name);

    /**
     * 按书籍编码 + 人物名模糊查询
     */
    @Select("SELECT * FROM t_person WHERE book_code = #{bookCode} AND name LIKE CONCAT('%', #{keyword}, '%') AND deleted = 0 LIMIT 50")
    List<Person> searchByName(@Param("bookCode") String bookCode, @Param("keyword") String keyword);

    /**
     * 列出书籍下所有人物
     */
    @Select("SELECT * FROM t_person WHERE book_code = #{bookCode} AND deleted = 0 ORDER BY id ASC")
    List<Person> listByBook(@Param("bookCode") String bookCode);

    /**
     * 列出 DIY 图谱下所有人物
     */
    @Select("SELECT * FROM t_person WHERE diy_uuid = #{uuid} AND deleted = 0 ORDER BY id ASC")
    List<Person> listByDiyUuid(@Param("uuid") String uuid);
}
