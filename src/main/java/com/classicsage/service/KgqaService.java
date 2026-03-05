package com.classicsage.service;

import com.classicsage.dto.response.GraphData;
import com.classicsage.dto.response.KgqaResponse;

/**
 * KGQA 智能问答服务
 *
 * @author classicsage
 */
public interface KgqaService {

    /**
     * 智能问答（Text2SQL 主链路）
     *
     * @param question  自然语言问题
     * @param bookCode  书籍编码
     * @param diyUuid   DIY 图谱 UUID（可选）
     * @return 问答响应
     */
    KgqaResponse answer(String question, String bookCode, String diyUuid);

    /**
     * 仅生成 SQL，不执行（用于前端预览）
     */
    String previewSql(String question, String bookCode);

    /**
     * 把 Text2SQL 返回的行集合转换为 GraphData
     */
    GraphData rowsToGraph(java.util.List<java.util.Map<String, Object>> rows, String bookCode);
}
