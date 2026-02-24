package com.classicsage.engine;

import com.classicsage.entity.RagChunk;
import com.classicsage.entity.RagVocabulary;
import com.classicsage.mapper.RagChunkMapper;
import com.classicsage.mapper.RagVocabularyMapper;
import com.classicsage.util.ChineseTokenizer;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;

/**
 * RAG 检索增强引擎（TF-IDF + 中文 bigram）
 *
 * <p>原 Python 系统中 RAGStore 的 Java 实现：
 * <ul>
 *     <li>构建索引：文本分块 → 中文分词 → TF-IDF 计算 → 持久化到 MySQL</li>
 *     <li>检索：查询向量化 → 余弦相似度排序 → Top-K</li>
 * </ul>
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RagEngine {

    private final RagChunkMapper ragChunkMapper;
    private final RagVocabularyMapper ragVocabularyMapper;
    private final ChineseTokenizer tokenizer;

    @Value("${classicsage.rag.chunk-min-size:50}")
    private int chunkMinSize;

    @Value("${classicsage.rag.chunk-max-size:300}")
    private int chunkMaxSize;

    @Value("${classicsage.rag.top-k-default:5}")
    private int topKDefault;

    @Value("${classicsage.rag.similarity-threshold:0.01}")
    private double similarityThreshold;

    private static final Pattern PARAGRAPH_SPLITTER = Pattern.compile("\\n{2,}");
    private static final Pattern LINE_SPLITTER = Pattern.compile("\\n");
    private static final Pattern SENTENCE_SPLITTER = Pattern.compile("([。！？!?])");

    // ============================================================
    // 索引构建
    // ============================================================

    /**
     * 构建索引并持久化到 MySQL
     *
     * @param ownerKey 归属（DIY uuid 或书籍编码）
     * @param text     原始文本
     * @param source   来源标识
     * @return 分块数量
     */
    @Transactional
    public int buildIndex(String ownerKey, String text, String source) {
        if (text == null || text.isBlank()) {
            log.warn("[RAG] 文本为空，跳过构建 ownerKey={}", ownerKey);
            return 0;
        }

        // 清理旧数据
        cleanIndex(ownerKey);

        // 1. 分块
        List<String> chunks = splitIntoChunks(text);
        log.info("[RAG] 文本分块完成 ownerKey={}, chunks={}", ownerKey, chunks.size());

        // 2. 持久化分块
        for (int i = 0; i < chunks.size(); i++) {
            ragChunkMapper.insert(new RagChunk()
                    .setOwnerKey(ownerKey)
                    .setChunkIndex(i)
                    .setContent(chunks.get(i))
                    .setSource(source));
        }

        // 3. 计算 TF-IDF 词汇表
        Map<String, Integer> df = new HashMap<>();
        List<List<String>> allTokens = new ArrayList<>();
        for (String chunk : chunks) {
            List<String> tokens = tokenizer.tokenize(chunk);
            allTokens.add(tokens);
            Set<String> seen = new HashSet<>(tokens);
            for (String t : seen) {
                df.merge(t, 1, Integer::sum);
            }
        }

        int docCount = chunks.size();
        int idx = 0;
        for (Map.Entry<String, Integer> entry : df.entrySet()) {
            String term = entry.getKey();
            int frequency = entry.getValue();
            double idf = Math.log((docCount + 1.0) / (frequency + 1.0)) + 1.0;
            ragVocabularyMapper.insert(new RagVocabulary()
                    .setOwnerKey(ownerKey)
                    .setTerm(term)
                    .setTermIndex(idx++)
                    .setDocFrequency(frequency)
                    .setIdf(idf));
        }
        log.info("[RAG] 词汇表构建完成 ownerKey={}, vocab_size={}", ownerKey, idx);

        return chunks.size();
    }

    /**
     * 文本分块（按段落 → 句子）
     */
    private List<String> splitIntoChunks(String text) {
        List<String> chunks = new ArrayList<>();
        String trimmed = text.trim();

        String[] paragraphs = PARAGRAPH_SPLITTER.split(trimmed);
        if (paragraphs.length <= 2) {
            paragraphs = LINE_SPLITTER.split(trimmed);
        }

        for (String para : paragraphs) {
            String p = para.trim();
            if (p.isEmpty() || p.length() < 5) {
                continue;
            }
            if (p.length() <= chunkMaxSize) {
                chunks.add(p);
            } else {
                splitLongParagraph(p, chunks);
            }
        }
        return chunks;
    }

    private void splitLongParagraph(String para, List<String> chunks) {
        String[] sentences = SENTENCE_SPLITTER.split(para);
        StringBuilder current = new StringBuilder();
        for (String sent : sentences) {
            if (current.length() + sent.length() > chunkMaxSize - 50 && current.length() > 0) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(sent);
        }
        if (current.length() > 0) {
            chunks.add(current.toString().trim());
        }
    }

    // ============================================================
    // 检索
    // ============================================================

    /**
     * 检索 Top-K 最相关文本块
     */
    public List<SearchHit> search(String ownerKey, String query, int topK) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        if (topK <= 0) {
            topK = topKDefault;
        }

        long start = System.currentTimeMillis();

        // 1. 加载词汇表
        List<RagVocabulary> vocab = ragVocabularyMapper.listByOwner(ownerKey);
        if (vocab.isEmpty()) {
            log.warn("[RAG] 词汇表为空 ownerKey={}", ownerKey);
            return Collections.emptyList();
        }
        Map<String, RagVocabulary> vocabMap = new HashMap<>();
        for (RagVocabulary v : vocab) {
            vocabMap.put(v.getTerm(), v);
        }

        // 2. 加载文本块
        List<RagChunk> chunks = ragChunkMapper.listByOwner(ownerKey);
        if (chunks.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 构造查询向量
        Map<Integer, Double> queryVec = buildVector(query, vocabMap);

        // 4. 计算每个 chunk 的相似度
        List<SearchHit> hits = new ArrayList<>();
        for (RagChunk chunk : chunks) {
            Map<Integer, Double> docVec = buildVector(chunk.getContent(), vocabMap);
            double sim = cosineSimilarity(queryVec, docVec);
            if (sim > similarityThreshold) {
                hits.add(new SearchHit(chunk.getChunkIndex(), chunk.getContent(), sim));
            }
        }

        // 5. 按相似度降序，截取 Top-K
        hits.sort((a, b) -> Double.compare(b.score, a.score));
        if (hits.size() > topK) {
            hits = hits.subList(0, topK);
        }

        // 6. 设置排名
        for (int i = 0; i < hits.size(); i++) {
            hits.get(i).rank = i + 1;
        }

        long elapsed = System.currentTimeMillis() - start;
        log.info("[RAG] 检索完成 ownerKey={}, query={}, hits={}, ms={}", ownerKey, query, hits.size(), elapsed);
        return hits;
    }

    private Map<Integer, Double> buildVector(String text, Map<String, RagVocabulary> vocabMap) {
        List<String> tokens = tokenizer.tokenize(text);
        Map<String, Integer> tf = new HashMap<>();
        for (String t : tokens) {
            tf.merge(t, 1, Integer::sum);
        }
        int total = Math.max(tokens.size(), 1);
        Map<Integer, Double> vec = new HashMap<>();
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            RagVocabulary v = vocabMap.get(e.getKey());
            if (v != null) {
                vec.put(v.getTermIndex(), ((double) e.getValue() / total) * v.getIdf());
            }
        }
        return vec;
    }

    private double cosineSimilarity(Map<Integer, Double> a, Map<Integer, Double> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Set<Integer> commonKeys = new HashSet<>(a.keySet());
        commonKeys.retainAll(b.keySet());
        if (commonKeys.isEmpty()) {
            return 0.0;
        }
        double dot = 0.0;
        for (Integer k : commonKeys) {
            dot += a.get(k) * b.get(k);
        }
        double normA = Math.sqrt(a.values().stream().mapToDouble(v -> v * v).sum());
        double normB = Math.sqrt(b.values().stream().mapToDouble(v -> v * v).sum());
        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        return dot / (normA * normB);
    }

    @Transactional
    public void cleanIndex(String ownerKey) {
        ragChunkMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RagChunk>()
                .eq("owner_key", ownerKey));
        ragVocabularyMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RagVocabulary>()
                .eq("owner_key", ownerKey));
    }

    /**
     * 检查是否已构建索引
     */
    public boolean isIndexReady(String ownerKey) {
        return ragChunkMapper.countByOwner(ownerKey) > 0;
    }

    // ============================================================
    // 内部数据结构
    // ============================================================

    @Data
    public static class SearchHit {
        private int rank;
        private final int chunkIndex;
        private final String text;
        private final double score;

        public SearchHit(int chunkIndex, String text, double score) {
            this.chunkIndex = chunkIndex;
            this.text = text;
            this.score = score;
        }
    }
}
