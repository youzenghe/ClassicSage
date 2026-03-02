package com.classicsage.service;

import com.classicsage.dto.response.GraphData;
import com.classicsage.entity.Person;

import java.util.List;

/**
 * 人物服务
 *
 * @author classicsage
 */
public interface PersonService {

    /**
     * 列出某书籍的全部人物（带缓存）
     */
    List<Person> listByBook(String bookCode);

    /**
     * 模糊搜索人物
     */
    List<Person> searchByName(String bookCode, String keyword);

    /**
     * 获取人物详情
     */
    Person getDetail(String bookCode, String name);

    /**
     * 获取人物简介 HTML（带缓存）
     */
    String getProfileHtml(String bookCode, String name);

    /**
     * 列出 DIY 图谱下的人物
     */
    List<Person> listByDiyUuid(String uuid);

    /**
     * 查询人物的相关图谱（人物 + 直接关系，便于前端力导图）
     */
    GraphData getRelatedGraph(String bookCode, String name);
}
