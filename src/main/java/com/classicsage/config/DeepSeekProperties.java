package com.classicsage.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * DeepSeek API 配置（@ConfigurationProperties 自动绑定）
 *
 * <p>对应 application.yml 中 <code>classicsage.deepseek.*</code> 配置项。
 * <strong>注意</strong>：API Key 不要在代码中硬编码，应通过环境变量或配置中心注入。
 *
 * @author classicsage
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "classicsage.deepseek")
public class DeepSeekProperties {

    /**
     * API Key（生产环境通过环境变量注入）
     */
    private String apiKey = "sk-xxxxxxxxxxxxxxxx";

    /**
     * API 基础地址
     */
    private String baseUrl = "https://api.deepseek.com/v1/chat/completions";

    /**
     * 模型名称
     */
    private String model = "deepseek-chat";

    /**
     * 请求超时时间（秒）
     */
    private Integer timeoutSeconds = 180;

    /**
     * 最大 Token 数
     */
    private Integer maxTokens = 2000;

    /**
     * 温度（0~1，越高越随机）
     */
    private Double temperature = 0.5;
}
