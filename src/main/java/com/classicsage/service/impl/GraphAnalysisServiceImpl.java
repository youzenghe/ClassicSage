package com.classicsage.service.impl;

import com.classicsage.client.DeepSeekClient;
import com.classicsage.dto.response.GraphAnalysisDto;
import com.classicsage.dto.response.GraphData;
import com.classicsage.service.GraphAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 图谱分析服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GraphAnalysisServiceImpl implements GraphAnalysisService {

    private final DeepSeekClient deepSeekClient;

    @Override
    public GraphAnalysisDto analyze(GraphData graph) {
        if (graph == null || graph.getData() == null) {
            return GraphAnalysisDto.builder().build();
        }

        List<GraphData.Node> nodes = graph.getData();
        List<GraphData.Link> links = graph.getLinks() == null ? new ArrayList<>() : graph.getLinks();
        int nodeCount = nodes.size();
        int linkCount = links.size();

        // 邻接表
        Map<Integer, Set<Integer>> adjAll = new HashMap<>();
        Map<Integer, Integer> outDeg = new HashMap<>();
        Map<Integer, Integer> inDeg = new HashMap<>();
        for (GraphData.Link link : links) {
            adjAll.computeIfAbsent(link.getSource(), k -> new HashSet<>()).add(link.getTarget());
            adjAll.computeIfAbsent(link.getTarget(), k -> new HashSet<>()).add(link.getSource());
            outDeg.merge(link.getSource(), 1, Integer::sum);
            inDeg.merge(link.getTarget(), 1, Integer::sum);
        }

        // 度中心性
        List<Map<String, Object>> degreeCentrality = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) {
            GraphData.Node n = nodes.get(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", n.getName());
            item.put("category", n.getCategoryName() != null ? n.getCategoryName() : "未知");
            item.put("degree", adjAll.getOrDefault(i, Collections.emptySet()).size());
            item.put("out_degree", outDeg.getOrDefault(i, 0));
            item.put("in_degree", inDeg.getOrDefault(i, 0));
            degreeCentrality.add(item);
        }
        degreeCentrality.sort((a, b) -> ((Integer) b.get("degree")).compareTo((Integer) a.get("degree")));

        // 阵营分布
        Map<String, Long> categoryCount = new HashMap<>();
        for (GraphData.Node n : nodes) {
            String c = n.getCategoryName() != null ? n.getCategoryName() : "未知";
            categoryCount.merge(c, 1L, Long::sum);
        }
        long totalNodes = nodeCount;
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        categoryCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("count", e.getValue());
                    item.put("percentage", totalNodes == 0 ? 0.0 : Math.round(e.getValue() * 1000.0 / totalNodes) / 10.0);
                    categoryStats.add(item);
                });

        // 关系类型分布
        Map<String, Long> relationCount = new HashMap<>();
        for (GraphData.Link l : links) {
            relationCount.merge(l.getValue() == null ? "未知关系" : l.getValue(), 1L, Long::sum);
        }
        List<Map<String, Object>> relationStats = new ArrayList<>();
        relationCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(15)
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("relation", e.getKey());
                    item.put("count", e.getValue());
                    relationStats.add(item);
                });

        // 阵营间关系
        Map<String, Long> categoryRelationCount = new HashMap<>();
        for (GraphData.Link link : links) {
            if (link.getSource() < nodeCount && link.getTarget() < nodeCount) {
                String src = nodes.get(link.getSource()).getCategoryName();
                String tgt = nodes.get(link.getTarget()).getCategoryName();
                if (src == null) src = "未知";
                if (tgt == null) tgt = "未知";
                categoryRelationCount.merge(src + " → " + tgt, 1L, Long::sum);
            }
        }
        List<Map<String, Object>> categoryRelations = new ArrayList<>();
        categoryRelationCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(10)
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("relation", e.getKey());
                    item.put("count", e.getValue());
                    categoryRelations.add(item);
                });

        // 孤立节点
        List<String> isolatedNodes = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) {
            if (adjAll.getOrDefault(i, Collections.emptySet()).isEmpty()) {
                isolatedNodes.add(nodes.get(i).getName());
            }
        }

        // 基础统计
        Map<String, Object> basicStats = new LinkedHashMap<>();
        basicStats.put("node_count", nodeCount);
        basicStats.put("link_count", linkCount);
        basicStats.put("category_count", categoryStats.size());
        double maxEdges = (double) nodeCount * (nodeCount - 1);
        basicStats.put("network_density", maxEdges > 0 ? Math.round(linkCount / maxEdges * 10000.0) / 10000.0 : 0);
        basicStats.put("avg_degree", nodeCount > 0 ? Math.round(linkCount * 2.0 / nodeCount * 100.0) / 100.0 : 0);

        return GraphAnalysisDto.builder()
                .basicStats(basicStats)
                .degreeCentrality(degreeCentrality.size() > 20 ? degreeCentrality.subList(0, 20) : degreeCentrality)
                .keyCharacters(degreeCentrality.size() > 10 ? degreeCentrality.subList(0, 10) : degreeCentrality)
                .categoryStats(categoryStats)
                .relationStats(relationStats)
                .categoryRelations(categoryRelations)
                .isolatedNodes(isolatedNodes)
                .build();
    }

    @Override
    public String generateAiReport(GraphAnalysisDto analysis) {
        Map<String, Object> stats = analysis.getBasicStats();
        List<Map<String, Object>> top = analysis.getKeyCharacters() == null
                ? Collections.emptyList()
                : analysis.getKeyCharacters().stream().limit(5).toList();

        StringBuilder topStr = new StringBuilder();
        for (Map<String, Object> c : top) {
            topStr.append(c.get("name")).append("(").append(c.get("degree")).append("个关系) ");
        }

        StringBuilder catStr = new StringBuilder();
        if (analysis.getCategoryStats() != null) {
            for (Map<String, Object> c : analysis.getCategoryStats()) {
                catStr.append(c.get("name")).append("(").append(c.get("count")).append("人) ");
            }
        }

        StringBuilder relStr = new StringBuilder();
        if (analysis.getRelationStats() != null) {
            analysis.getRelationStats().stream().limit(5).forEach(r ->
                    relStr.append(r.get("relation")).append("(").append(r.get("count")).append("次) "));
        }

        String prompt = String.format("""
                请基于以下知识图谱统计数据，生成一份专业的人物关系分析报告。

                【基础数据】
                - 总人物数：%s 人
                - 总关系数：%s 条
                - 阵营数量：%s 个
                - 网络密度：%s
                - 平均关系数：%s

                【核心人物】（按关系连接数排名）
                %s

                【阵营分布】
                %s

                【主要关系类型】
                %s

                请从以下角度生成 800-1200 字的专业报告：
                1. 整体人物关系网络特征
                2. 核心人物分析（为什么他们处于网络中心）
                3. 阵营势力分析
                4. 关系模式特点
                5. 总结与洞察

                语言专业但易懂，结合数据分析。
                """,
                stats.get("node_count"), stats.get("link_count"), stats.get("category_count"),
                stats.get("network_density"), stats.get("avg_degree"),
                topStr, catStr, relStr);

        try {
            return deepSeekClient.chat("你是一个专业的社会网络分析专家和文学评论家，擅长从人物关系网络中发现深层规律和洞察。",
                    prompt, 0.7, 2000);
        } catch (Exception e) {
            log.error("[图谱分析] AI 报告生成失败: {}", e.getMessage());
            return "AI 报告生成失败：" + e.getMessage();
        }
    }
}
