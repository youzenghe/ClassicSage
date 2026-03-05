package com.classicsage.service.impl;

import com.classicsage.client.DeepSeekClient;
import com.classicsage.common.constant.CommonConstants;
import com.classicsage.dto.response.GraphData;
import com.classicsage.dto.response.KgqaResponse;
import com.classicsage.engine.Text2SqlEngine;
import com.classicsage.entity.KgqaHistory;
import com.classicsage.entity.Person;
import com.classicsage.mapper.KgqaHistoryMapper;
import com.classicsage.mapper.PersonMapper;
import com.classicsage.service.KgqaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * KGQA 服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KgqaServiceImpl implements KgqaService {

    private final Text2SqlEngine text2SqlEngine;
    private final DeepSeekClient deepSeekClient;
    private final PersonMapper personMapper;
    private final KgqaHistoryMapper kgqaHistoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public KgqaResponse answer(String question, String bookCode, String diyUuid) {
        long start = System.currentTimeMillis();
        String cacheKey = CommonConstants.CACHE_KGQA + md5(bookCode + ":" + question);

        // 1. 缓存命中直接返回
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof KgqaResponse cachedResp) {
            return cachedResp;
        }

        // 2. Text2SQL 生成并执行
        Map<String, Object> sqlResult = text2SqlEngine.executeQuery(question, bookCode);
        String sql = (String) sqlResult.getOrDefault("sql", "");
        boolean success = (Boolean) sqlResult.getOrDefault("success", false);
        List<Map<String, Object>> rows = success
                ? (List<Map<String, Object>>) sqlResult.getOrDefault("rows", Collections.emptyList())
                : Collections.emptyList();

        // 3. 行转图谱
        GraphData graph = rowsToGraph(rows, bookCode);

        // 4. 调 DeepSeek 生成自然语言回答
        String aiAnswer = generateAiAnswer(question, graph, bookCode);

        // 5. 构建响应
        KgqaResponse response = KgqaResponse.builder()
                .success(success)
                .question(question)
                .provider("text2sql")
                .graph(graph)
                .aiAnswer(aiAnswer)
                .hitCount(rows.size())
                .generatedSql(sql)
                .error(success ? null : (String) sqlResult.getOrDefault("error", ""))
                .build();

        // 6. 写入缓存
        redisTemplate.opsForValue().set(cacheKey, response, CommonConstants.TTL_KGQA, TimeUnit.SECONDS);

        // 7. 异步落历史
        try {
            kgqaHistoryMapper.insert(new KgqaHistory()
                    .setBookCode(bookCode)
                    .setQuestion(question)
                    .setGeneratedSql(sql)
                    .setHitCount(rows.size())
                    .setProvider("text2sql")
                    .setSuccess(success ? 1 : 0)
                    .setElapsedMs(System.currentTimeMillis() - start));
        } catch (Exception ignored) {
        }

        return response;
    }

    @Override
    public String previewSql(String question, String bookCode) {
        return text2SqlEngine.generateSql(question, bookCode);
    }

    @Override
    public GraphData rowsToGraph(List<Map<String, Object>> rows, String bookCode) {
        if (rows == null || rows.isEmpty()) {
            return GraphData.builder().data(new ArrayList<>()).links(new ArrayList<>()).build();
        }

        Map<String, Integer> nameIndex = new LinkedHashMap<>();
        List<GraphData.Node> nodes = new ArrayList<>();
        List<GraphData.Link> links = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            // 兼容字段命名 source_name/sourceName 和 target_name/targetName 和 name
            String src = pickStr(row, "source_name", "sourceName");
            String tgt = pickStr(row, "target_name", "targetName");
            String rel = pickStr(row, "relation_type", "relationType", "value");
            String name = pickStr(row, "name");
            String category = pickStr(row, "category");
            Integer categoryIndex = pickInt(row, "category_index", "categoryIndex");

            // 关系行
            if (src != null && tgt != null) {
                ensureNode(src, bookCode, nameIndex, nodes, null, null);
                ensureNode(tgt, bookCode, nameIndex, nodes, null, null);
                if (rel != null) {
                    links.add(GraphData.Link.builder()
                            .source(nameIndex.get(src))
                            .target(nameIndex.get(tgt))
                            .value(rel)
                            .build());
                }
            } else if (name != null) {
                // 人物行
                ensureNode(name, bookCode, nameIndex, nodes, category, categoryIndex);
            }
        }

        return GraphData.builder().data(nodes).links(links).build();
    }

    private void ensureNode(String name, String bookCode, Map<String, Integer> idx,
                             List<GraphData.Node> nodes, String category, Integer categoryIndex) {
        if (idx.containsKey(name)) {
            return;
        }
        GraphData.Node node;
        if (category != null || categoryIndex != null) {
            node = GraphData.Node.builder()
                    .name(name)
                    .category(categoryIndex == null ? 0 : categoryIndex)
                    .categoryName(category)
                    .build();
        } else {
            // 反查 t_person 拿 category
            Person p = bookCode != null ? personMapper.selectByBookAndName(bookCode, name) : null;
            node = GraphData.Node.builder()
                    .name(name)
                    .category(p != null && p.getCategoryIndex() != null ? p.getCategoryIndex() : 0)
                    .categoryName(p != null ? p.getCategory() : null)
                    .build();
        }
        idx.put(name, nodes.size());
        nodes.add(node);
    }

    private String generateAiAnswer(String question, GraphData graph, String bookCode) {
        if (graph == null || graph.getData().isEmpty()) {
            // 无图谱命中，让 LLM 兜底回答
            String prompt = String.format("""
                    用户问题：%s

                    注意：当前没有检索到相关的图谱信息。
                    请基于你对中国古典名著（特别是当前书籍 %s）的了解，尽可能回答这个问题。
                    回答要简洁明了，150-300 字。
                    """, question, bookCode);
            try {
                return deepSeekClient.chat("你是一个文学分析助手，擅长回答关于中国古典名著的人物关系和情节问题。", prompt);
            } catch (Exception e) {
                return "暂无信息。";
            }
        }

        StringBuilder ctx = new StringBuilder();
        ctx.append("【知识图谱信息】\n");
        ctx.append("相关人物：");
        ctx.append(String.join(", ",
                graph.getData().stream().map(GraphData.Node::getName).limit(15).toList()));
        ctx.append("\n人物关系：\n");
        int count = 0;
        for (GraphData.Link link : graph.getLinks()) {
            if (count++ >= 15) break;
            String s = graph.getData().get(link.getSource()).getName();
            String t = graph.getData().get(link.getTarget()).getName();
            ctx.append(String.format("- %s 是 %s 的 %s%n", s, t, link.getValue()));
        }

        String prompt = String.format("""
                基于以下知识图谱信息，回答用户的问题。

                %s

                用户问题：%s

                要求：
                1. 优先使用图谱信息回答
                2. 回答简洁明了，200-400 字
                3. 必要时补充作品背景
                """, ctx, question);

        try {
            return deepSeekClient.chat("你是一个文学分析助手，擅长回答关于中国古典名著的人物关系和情节问题。", prompt);
        } catch (Exception e) {
            return "AI 回答生成失败：" + e.getMessage();
        }
    }

    private static String pickStr(Map<String, Object> row, String... keys) {
        for (String k : keys) {
            Object v = row.get(k);
            if (v != null) return v.toString();
        }
        return null;
    }

    private static Integer pickInt(Map<String, Object> row, String... keys) {
        for (String k : keys) {
            Object v = row.get(k);
            if (v instanceof Number n) return n.intValue();
            if (v instanceof String s) {
                try { return Integer.parseInt(s); } catch (Exception ignored) {}
            }
        }
        return null;
    }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
