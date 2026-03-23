package com.classicsage.mq.producer;

import com.classicsage.mq.constant.MqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Multi-Agent 异步分析任务生产者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentAnalyzeProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String taskId, String question, String ownerKey) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("taskId", taskId);
        msg.put("question", question);
        msg.put("ownerKey", ownerKey);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_AGENT_ANALYZE, msg);
        log.info("[MQ] 发送 Agent 分析任务 taskId={}, question={}", taskId, question);
    }
}
