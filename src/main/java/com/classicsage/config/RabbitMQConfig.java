package com.classicsage.config;

import com.classicsage.mq.constant.MqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置
 *
 * <p>队列规划：
 * <ul>
 *     <li>kg.import.queue       - 三元组批量导入 MySQL + 同步 Neo4j</li>
 *     <li>rag.build.queue       - 异步构建 RAG 索引</li>
 *     <li>agent.analyze.queue   - Multi-Agent 协作分析</li>
 *     <li>report.generate.queue - 异步生成 AI 报告</li>
 *     <li>deepseek.relation.queue - DeepSeek 网络模式生成关系三元组</li>
 * </ul>
 *
 * @author classicsage
 */
@Configuration
public class RabbitMQConfig {

    /**
     * 业务交换机
     */
    @Bean
    public DirectExchange classicSageExchange() {
        return new DirectExchange(MqConstants.EXCHANGE_BUSINESS, true, false);
    }

    /**
     * 死信交换机
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(MqConstants.EXCHANGE_DLX, true, false);
    }

    // ===================== 队列声明 =====================

    @Bean
    public Queue kgImportQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_KG_IMPORT)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DLX)
                .build();
    }

    @Bean
    public Queue ragBuildQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_RAG_BUILD)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DLX)
                .build();
    }

    @Bean
    public Queue agentAnalyzeQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_AGENT_ANALYZE)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DLX)
                .build();
    }

    @Bean
    public Queue reportGenerateQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_REPORT_GENERATE)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DLX)
                .build();
    }

    @Bean
    public Queue deepSeekRelationQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_DEEPSEEK_RELATION)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DLX)
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(MqConstants.QUEUE_DLX).build();
    }

    // ===================== 绑定关系 =====================

    @Bean
    public Binding kgImportBinding() {
        return BindingBuilder.bind(kgImportQueue()).to(classicSageExchange()).with(MqConstants.ROUTING_KEY_KG_IMPORT);
    }

    @Bean
    public Binding ragBuildBinding() {
        return BindingBuilder.bind(ragBuildQueue()).to(classicSageExchange()).with(MqConstants.ROUTING_KEY_RAG_BUILD);
    }

    @Bean
    public Binding agentAnalyzeBinding() {
        return BindingBuilder.bind(agentAnalyzeQueue()).to(classicSageExchange()).with(MqConstants.ROUTING_KEY_AGENT_ANALYZE);
    }

    @Bean
    public Binding reportGenerateBinding() {
        return BindingBuilder.bind(reportGenerateQueue()).to(classicSageExchange()).with(MqConstants.ROUTING_KEY_REPORT_GENERATE);
    }

    @Bean
    public Binding deepSeekRelationBinding() {
        return BindingBuilder.bind(deepSeekRelationQueue()).to(classicSageExchange()).with(MqConstants.ROUTING_KEY_DEEPSEEK_RELATION);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(MqConstants.ROUTING_KEY_DLX);
    }

    /**
     * 消息转换器：使用 Jackson 序列化为 JSON
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
