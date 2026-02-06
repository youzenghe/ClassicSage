package com.classicsage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.classicsage.entity.Book;
import org.apache.ibatis.annotations.Mapper;

/**
 * 书籍 Mapper
 *
 * @author classicsage
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {
}
