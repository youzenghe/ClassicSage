package com.classicsage.service;

import com.classicsage.dto.response.GraphAnalysisDto;
import com.classicsage.dto.response.GraphData;

/**
 * 图谱分析服务（度中心性、阵营分布、关系频率等）
 *
 * @author classicsage
 */
public interface GraphAnalysisService {

    /**
     * 计算图谱分析数据
     */
    GraphAnalysisDto analyze(GraphData graph);

    /**
     * 调用 DeepSeek 生成 AI 分析报告
     */
    String generateAiReport(GraphAnalysisDto analysis);
}
