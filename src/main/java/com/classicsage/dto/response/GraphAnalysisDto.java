package com.classicsage.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 图谱分析报告统计数据
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GraphAnalysisDto implements Serializable {
    /** 基础统计 */
    private Map<String, Object> basicStats;
    /** 度中心性排名 */
    private List<Map<String, Object>> degreeCentrality;
    /** 阵营分布 */
    private List<Map<String, Object>> categoryStats;
    /** 关系类型分布 */
    private List<Map<String, Object>> relationStats;
    /** 关键人物 */
    private List<Map<String, Object>> keyCharacters;
    /** 孤立节点 */
    private List<String> isolatedNodes;
    /** 阵营间关系 */
    private List<Map<String, Object>> categoryRelations;
}
