package com.classicsage.engine;

import com.classicsage.client.DeepSeekClient;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 三元组解析器
 *
 * <p>能力：
 * <ul>
 *     <li>从 DeepSeek 生成的文本中解析人物关系三元组</li>
 *     <li>调用 DeepSeek 根据书名生成关系三元组（网络模式）</li>
 *     <li>调用 DeepSeek 从用户上传文本中抽取关系（上传模式）</li>
 * </ul>
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TripleParser {

    private final DeepSeekClient deepSeekClient;

    /**
     * 网络模式 - 根据书名/作品名生成三元组
     */
    private static final String GENERATE_FROM_NAME_PROMPT = """
            你是一个书籍阅读专家。
            用户输入一个书籍/作品名称（也可能是游戏、电视剧等含人物关系的作品名）。
            请生成该作品的人物关系三元组列表。

            输出严格格式：
            每行一条三元组，使用半角逗号分隔：
            前者人物名,后者人物名,前者相对于后者的单向关系,前者所属阵营,后者所属阵营

            示例：
            鲁迅,周海婴,父亲,周家,周家

            注意：
            1. 关系是「前者相对于后者」的单向关系，不允许双向（如「父子」）
            2. 阵营第一次出现时设定，之后保持一致
            3. 人物较少的作品尽量列出全部关系；人物多的作品至少 35 条
            4. 只输出三元组，不要任何解释文字
            """;

    /**
     * 上传模式 - 从已有文本中抽取三元组
     */
    private static final String EXTRACT_FROM_TEXT_PROMPT = """
            你是一个文本分析专家，专门从文本中提取人物关系。
            用户会给你一段包含人物关系的文本，你需要分析并提取出所有的人物关系。

            输出严格格式：
            每行一条三元组：
            人物1,人物2,人物1对人物2的关系,人物1所属阵营,人物2所属阵营

            注意：
            1. 关系必须是单向的，表示前者对后者的关系
            2. 如果文本中没有明确阵营信息，可以根据上下文推测或使用通用阵营
            3. 一个句子可能包含多个关系，都要提取出来
            4. 使用半角逗号分隔，不要有多余的空格
            5. 不要输出任何解释文字，只输出三元组
            """;

    /**
     * 网络模式 - 调用 DeepSeek 根据书名生成
     */
    public List<Triple> generateFromBookName(String bookName) {
        if (bookName == null || bookName.isBlank()) {
            return new ArrayList<>();
        }
        String response = deepSeekClient.chat(GENERATE_FROM_NAME_PROMPT, bookName, 0.5, 5000);
        return parse(response);
    }

    /**
     * 上传模式 - 从原文抽取
     */
    public List<Triple> extractFromText(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }
        String response = deepSeekClient.chat(EXTRACT_FROM_TEXT_PROMPT, text, 0.3, 5000);
        return parse(response);
    }

    /**
     * 解析多行三元组文本
     */
    public List<Triple> parse(String content) {
        List<Triple> triples = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return triples;
        }
        for (String line : content.split("\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
                continue;
            }
            // 兼容全角逗号
            String normalized = trimmed.replace("，", ",");
            String[] parts = normalized.split(",");
            if (parts.length != 5) {
                continue;
            }
            triples.add(new Triple(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim()
            ));
        }
        log.info("[TripleParser] 解析得到 {} 条三元组", triples.size());
        return triples;
    }

    /**
     * 三元组 POJO
     */
    @Data
    public static class Triple {
        /** 源人物 */
        private final String source;
        /** 目标人物 */
        private final String target;
        /** 关系（前者对后者的关系） */
        private final String relation;
        /** 源阵营 */
        private final String sourceCategory;
        /** 目标阵营 */
        private final String targetCategory;
    }
}
