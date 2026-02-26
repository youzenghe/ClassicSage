package com.classicsage.engine;

import com.classicsage.client.DeepSeekClient;
import com.classicsage.common.enums.AgentType;
import com.classicsage.dto.response.AgentResultDto;
import com.classicsage.dto.response.GraphData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Multi-Agent 协作引擎
 *
 * <p>4 个虚拟 Agent 链式执行（共用一个 DeepSeek 模型，不同 System Prompt）：
 * <ol>
 *     <li>Reader 阅读理解：从 RAG 片段中提取证据</li>
 *     <li>Extractor 知识抽取：分析图谱关系</li>
 *     <li>Reasoner 推理分析：综合证据深度推理</li>
 *     <li>Writer 报告生成：整合产出最终报告</li>
 * </ol>
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MultiAgentEngine {

    private final DeepSeekClient deepSeekClient;

    @Value("${classicsage.agent.temperature-reader:0.5}")
    private Double tempReader;
    @Value("${classicsage.agent.temperature-extractor:0.5}")
    private Double tempExtractor;
    @Value("${classicsage.agent.temperature-reasoner:0.7}")
    private Double tempReasoner;
    @Value("${classicsage.agent.temperature-writer:0.5}")
    private Double tempWriter;

    // ============================================================
    // System Prompts
    // ============================================================

    private static final String READER_PROMPT = """
            你是一位专业的文学阅读专家，擅长深度阅读中国古典名著。
            你的任务是：根据用户问题，从提供的原文片段中提取最相关的证据和情节。

            要求：
            1. 仔细阅读每个原文片段
            2. 找出与问题最相关的内容
            3. 用简洁的语言总结关键信息
            4. 标注信息来源（哪个片段）
            5. 如果原文不足以回答问题，诚实说明

            输出格式：
            【关键发现】
            - 发现1：...（来源：片段X）
            - 发现2：...（来源：片段X）

            【原文证据】
            引用最相关的1-2句原文
            """;

    private static final String EXTRACTOR_PROMPT = """
            你是一位知识图谱分析专家，擅长分析人物关系网络。
            你的任务是：分析知识图谱中的人物关系数据，提取有价值的关系信息。

            要求：
            1. 分析人物之间的直接关系
            2. 发现潜在的间接关系链
            3. 识别核心人物和边缘人物
            4. 总结关系模式和特点

            输出格式：
            【直接关系】
            - A 与 B：XX 关系

            【关系网络特征】
            - 核心人物：...
            - 关系特点：...
            """;

    private static final String REASONER_PROMPT = """
            你是一位文学评论家和逻辑推理专家，擅长深度分析文学作品。
            你的任务是：基于阅读 Agent 和知识 Agent 提供的信息，进行深度推理分析。

            要求：
            1. 综合所有信息进行推理
            2. 分析因果关系和动机
            3. 提出有洞察力的观点
            4. 论证要有理有据
            5. 可以提出合理推测，但要标明

            输出格式：
            【核心分析】
            （主要观点和推理过程）

            【深层洞察】
            （更深层的理解和解读）

            【推测与假设】
            （如有推测，标明依据）
            """;

    private static final String WRITER_PROMPT = """
            你是一位专业的文学研究报告撰写专家。
            你的任务是：整合所有 Agent 的分析结果，生成一份结构清晰、论证严密的学术分析报告。

            要求：
            1. 采用「论点-论据-结论」的学术论证结构
            2. 论点鲜明，开篇点题
            3. 论据充分，引用原文和知识图谱数据作为支撑
            4. 推理严密，逻辑清晰
            5. 结论有力，回应论点

            输出格式（严格遵循）：

            ## 核心论点
            （用 1-2 句话明确回答用户的问题，这是你的核心观点）

            ## 论据支撑

            ### 原文证据
            （引用原著中的关键情节、对话或描写，说明如何支撑论点）

            ### 关系佐证
            （基于人物关系网络的分析，说明人物关系如何印证论点）

            ### 逻辑推演
            （基于以上证据的推理过程，展示从证据到论点的逻辑链条）

            ## 研究结论
            （总结核心发现，并提出 1 个延伸思考或学术价值）
            """;

    // ============================================================
    // 执行入口
    // ============================================================

    /**
     * 执行完整 4 Agent 协作流程
     *
     * @return 4 个 AgentResultDto，按 Reader → Extractor → Reasoner → Writer 顺序
     */
    public List<AgentResultDto> analyze(String question, List<RagEngine.SearchHit> ragHits, GraphData kgData) {
        List<AgentResultDto> results = new ArrayList<>();

        // 1. Reader
        String readerCtx = buildReaderContext(question, ragHits);
        AgentResultDto reader = runAgent(AgentType.READER, readerCtx, tempReader);
        results.add(reader);

        // 2. Extractor
        String extractorCtx = buildExtractorContext(question, kgData);
        AgentResultDto extractor = runAgent(AgentType.EXTRACTOR, extractorCtx, tempExtractor);
        results.add(extractor);

        // 3. Reasoner
        String reasonerCtx = buildReasonerContext(question, reader.getResult(), extractor.getResult());
        AgentResultDto reasoner = runAgent(AgentType.REASONER, reasonerCtx, tempReasoner);
        results.add(reasoner);

        // 4. Writer
        String writerCtx = buildWriterContext(question, reader.getResult(), extractor.getResult(), reasoner.getResult());
        AgentResultDto writer = runAgent(AgentType.WRITER, writerCtx, tempWriter);
        results.add(writer);

        return results;
    }

    /**
     * 流式执行 4 Agent 协作（每完成一个 Agent 推送一次）
     *
     * @return Flux<AgentResultDto> 4 条事件流
     */
    public Flux<AgentResultDto> analyzeStream(String question, List<RagEngine.SearchHit> ragHits, GraphData kgData) {
        return Flux.create(sink -> {
            try {
                String readerCtx = buildReaderContext(question, ragHits);
                AgentResultDto reader = runAgent(AgentType.READER, readerCtx, tempReader);
                sink.next(reader);

                String extractorCtx = buildExtractorContext(question, kgData);
                AgentResultDto extractor = runAgent(AgentType.EXTRACTOR, extractorCtx, tempExtractor);
                sink.next(extractor);

                String reasonerCtx = buildReasonerContext(question, reader.getResult(), extractor.getResult());
                AgentResultDto reasoner = runAgent(AgentType.REASONER, reasonerCtx, tempReasoner);
                sink.next(reasoner);

                String writerCtx = buildWriterContext(question, reader.getResult(), extractor.getResult(), reasoner.getResult());
                AgentResultDto writer = runAgent(AgentType.WRITER, writerCtx, tempWriter);
                sink.next(writer);

                sink.complete();
            } catch (Exception e) {
                sink.error(e);
            }
        });
    }

    // ============================================================
    // 单 Agent 调用
    // ============================================================

    private AgentResultDto runAgent(AgentType type, String userPrompt, double temperature) {
        long start = System.currentTimeMillis();
        String systemPrompt = getSystemPrompt(type);
        String result;
        try {
            result = deepSeekClient.chat(systemPrompt, userPrompt, temperature, 1500);
        } catch (Exception e) {
            log.error("[Agent {}] 执行失败: {}", type.getCode(), e.getMessage());
            result = "[Agent 调用失败：" + e.getMessage() + "]";
        }
        long elapsed = System.currentTimeMillis() - start;
        return AgentResultDto.builder()
                .agent(type.getCode())
                .name(type.getName())
                .icon(type.getIcon())
                .description(type.getDescription())
                .result(result)
                .elapsedMs(elapsed)
                .build();
    }

    private String getSystemPrompt(AgentType type) {
        return switch (type) {
            case READER -> READER_PROMPT;
            case EXTRACTOR -> EXTRACTOR_PROMPT;
            case REASONER -> REASONER_PROMPT;
            case WRITER -> WRITER_PROMPT;
        };
    }

    // ============================================================
    // 上下文构造
    // ============================================================

    private String buildReaderContext(String question, List<RagEngine.SearchHit> hits) {
        StringBuilder sb = new StringBuilder("用户问题：").append(question).append("\n\n");
        if (hits != null && !hits.isEmpty()) {
            sb.append("【原文片段】\n");
            for (int i = 0; i < hits.size(); i++) {
                RagEngine.SearchHit hit = hits.get(i);
                sb.append(String.format("片段%d：%s%n%n", i + 1, hit.getText()));
            }
        } else {
            sb.append("【原文片段】\n暂无原文数据，请基于已知信息分析。\n");
        }
        return sb.toString();
    }

    private String buildExtractorContext(String question, GraphData kgData) {
        StringBuilder sb = new StringBuilder("用户问题：").append(question).append("\n\n");
        if (kgData != null && kgData.getData() != null && !kgData.getData().isEmpty()) {
            sb.append("【知识图谱数据】\n");
            sb.append("相关人物：");
            sb.append(String.join(", ",
                    kgData.getData().stream().map(GraphData.Node::getName).limit(10).toList()));
            sb.append("\n人物关系：\n");
            int count = 0;
            for (GraphData.Link link : kgData.getLinks()) {
                if (count++ >= 15) break;
                String src = (link.getSource() != null && link.getSource() < kgData.getData().size())
                        ? kgData.getData().get(link.getSource()).getName() : "?";
                String tgt = (link.getTarget() != null && link.getTarget() < kgData.getData().size())
                        ? kgData.getData().get(link.getTarget()).getName() : "?";
                sb.append(String.format("- %s → %s：%s%n", src, tgt, link.getValue()));
            }
        } else {
            sb.append("【知识图谱数据】\n暂无图谱数据，请基于已知信息分析。\n");
        }
        return sb.toString();
    }

    private String buildReasonerContext(String question, String readerResult, String extractorResult) {
        return String.format("""
                用户问题：%s

                【阅读 Agent 分析结果】
                %s

                【知识 Agent 分析结果】
                %s

                请基于以上两个 Agent 的分析，进行深度推理。
                """, question, readerResult, extractorResult);
    }

    private String buildWriterContext(String question, String reader, String extractor, String reasoner) {
        return String.format("""
                用户问题：%s

                【阅读 Agent - 原文证据】
                %s

                【知识 Agent - 关系分析】
                %s

                【推理 Agent - 深度分析】
                %s

                请整合以上所有分析，生成最终报告。
                """, question, reader, extractor, reasoner);
    }
}
