package com.classicsage.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置
 *
 * <p>用途：
 * <ul>
 *     <li>图谱 JSON 缓存</li>
 *     <li>人物简介缓存</li>
 *     <li>KGQA 结果缓存</li>
 *     <li>RAG 索引词汇表缓存</li>
 *     <li>Multi-Agent 分析结果缓存</li>
 *     <li>Lua 限流脚本</li>
 * </ul>
 *
 * @author classicsage
 */
@Configuration
public class RedisConfig {

    /**
     * 自定义 RedisTemplate：使用 String 序列化 key，JSON 序列化 value
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key 用 String 序列化器
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Value 用 JSON 序列化器（带类型信息，支持泛型）
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.registerModule(new JavaTimeModule());
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * 滑动窗口限流 Lua 脚本
     */
    @Bean("rateLimitScript")
    public DefaultRedisScript<Long> rateLimitScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new org.springframework.core.io.ClassPathResource("lua/rate_limit.lua"));
        script.setResultType(Long.class);
        return script;
    }

    /**
     * RAG 词汇表原子更新 Lua 脚本
     */
    @Bean("ragAtomicUpdateScript")
    public DefaultRedisScript<Long> ragAtomicUpdateScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new org.springframework.core.io.ClassPathResource("lua/rag_atomic_update.lua"));
        script.setResultType(Long.class);
        return script;
    }
}
