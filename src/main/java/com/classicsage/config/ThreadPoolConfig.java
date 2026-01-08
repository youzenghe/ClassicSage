package com.classicsage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置
 *
 * <p>用途：
 * <ul>
 *     <li>multiAgentExecutor：Multi-Agent 4 个 Agent 并行执行</li>
 *     <li>deepSeekExecutor：DeepSeek 接口异步调用（避免阻塞主线程）</li>
 *     <li>ragBuildExecutor：RAG 索引异步构建</li>
 * </ul>
 *
 * @author classicsage
 */
@Configuration
@EnableAsync
public class ThreadPoolConfig {

    /**
     * Multi-Agent 协作专用线程池
     */
    @Bean("multiAgentExecutor")
    public Executor multiAgentExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(64);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("multi-agent-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    /**
     * DeepSeek API 调用专用线程池
     */
    @Bean("deepSeekExecutor")
    public Executor deepSeekExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);
        executor.setMaxPoolSize(32);
        executor.setQueueCapacity(128);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("deepseek-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * RAG 索引构建线程池
     */
    @Bean("ragBuildExecutor")
    public Executor ragBuildExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(16);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("rag-build-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
