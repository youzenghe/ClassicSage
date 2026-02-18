package com.classicsage.client;

import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.ResultCode;
import com.classicsage.config.DeepSeekProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek API 客户端
 *
 * <p>封装 DeepSeek-chat 接口调用，提供：
 * <ul>
 *     <li>普通对话（同步）</li>
 *     <li>普通对话（异步 Mono）</li>
 *     <li>流式对话（SSE）</li>
 * </ul>
 *
 * <p>使用 WebClient 实现，支持响应式调用。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    private final DeepSeekProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
        log.info("DeepSeek 客户端初始化完成，base-url={}, model={}", properties.getBaseUrl(), properties.getModel());
    }

    // ============================================================
    // 同步调用
    // ============================================================

    /**
     * 同步调用 DeepSeek 完成一次对话。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return DeepSeek 返回的文本内容
     */
    public String chat(String systemPrompt, String userPrompt) {
        return chat(systemPrompt, userPrompt, properties.getTemperature(), properties.getMaxTokens());
    }

    public String chat(String systemPrompt, String userPrompt, Double temperature, Integer maxTokens) {
        Map<String, Object> payload = buildPayload(systemPrompt, userPrompt, temperature, maxTokens, false);
        try {
            String response = webClient.post()
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                    .block();
            return parseChoiceContent(response);
        } catch (Exception e) {
            log.error("[DeepSeek 调用失败] {}", e.getMessage());
            throw new BizException(ResultCode.EXTERNAL_API_ERROR, "DeepSeek 调用失败: " + e.getMessage());
        }
    }

    // ============================================================
    // 异步 Mono 调用
    // ============================================================

    public Mono<String> chatAsync(String systemPrompt, String userPrompt) {
        return chatAsync(systemPrompt, userPrompt, properties.getTemperature(), properties.getMaxTokens());
    }

    public Mono<String> chatAsync(String systemPrompt, String userPrompt, Double temperature, Integer maxTokens) {
        Map<String, Object> payload = buildPayload(systemPrompt, userPrompt, temperature, maxTokens, false);
        return webClient.post()
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .map(this::parseChoiceContent)
                .doOnError(e -> log.error("[DeepSeek 异步调用失败] {}", e.getMessage()));
    }

    // ============================================================
    // 流式调用（SSE）
    // ============================================================

    /**
     * 流式调用 DeepSeek，逐 token 返回。
     *
     * @return Flux<String> 每条元素为一个 token 文本
     */
    public Flux<String> chatStream(String systemPrompt, String userPrompt) {
        Map<String, Object> payload = buildPayload(systemPrompt, userPrompt,
                properties.getTemperature(), properties.getMaxTokens(), true);
        return webClient.post()
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(payload)
                .retrieve()
                .bodyToFlux(String.class)
                .timeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .map(this::parseStreamChunk)
                .filter(s -> !s.isEmpty())
                .doOnError(e -> log.error("[DeepSeek 流式调用失败] {}", e.getMessage()));
    }

    // ============================================================
    // 内部辅助方法
    // ============================================================

    private Map<String, Object> buildPayload(String systemPrompt, String userPrompt,
                                             Double temperature, Integer maxTokens, boolean stream) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", properties.getModel());
        payload.put("temperature", temperature);
        payload.put("max_tokens", maxTokens);
        payload.put("stream", stream);
        payload.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt == null ? "" : systemPrompt),
                Map.of("role", "user", "content", userPrompt == null ? "" : userPrompt)
        ));
        return payload;
    }

    private String parseChoiceContent(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                String content = choices.get(0).path("message").path("content").asText("");
                return content.trim();
            }
            return "";
        } catch (Exception e) {
            log.error("[DeepSeek 响应解析失败] body={}", response, e);
            return "";
        }
    }

    private String parseStreamChunk(String chunk) {
        if (chunk == null || chunk.isBlank() || "[DONE]".equals(chunk.trim())) {
            return "";
        }
        try {
            JsonNode root = objectMapper.readTree(chunk);
            JsonNode delta = root.path("choices").path(0).path("delta").path("content");
            return delta.asText("");
        } catch (Exception e) {
            return "";
        }
    }
}
