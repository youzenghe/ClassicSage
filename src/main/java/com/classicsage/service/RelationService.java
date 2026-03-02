package com.classicsage.service;

import com.classicsage.dto.response.GraphData;
import com.classicsage.entity.Relation;

import java.util.List;
import java.util.Map;

/**
 * 关系服务
 *
 * @author classicsage
 */
public interface RelationService {

    /**
     * 获取某书籍的全部关系图（带缓存）
     */
    GraphData getFullGraph(String bookCode);

    /**
     * 获取 DIY 图谱
     */
    GraphData getDiyGraph(String diyUuid);

    /**
     * 列出书籍下所有关系
     */
    List<Relation> listByBook(String bookCode);

    /**
     * 关系类型频率统计（用于词云/眼球图）
     */
    List<Map<String, Object>> countByRelationType(String bookCode);

    /**
     * 批量插入关系（用于 RabbitMQ 异步导入）
     */
    int batchInsert(List<Relation> relations);

    /**
     * 清除某 ownerKey 的图谱缓存
     */
    void evictGraphCache(String ownerKey);
}
