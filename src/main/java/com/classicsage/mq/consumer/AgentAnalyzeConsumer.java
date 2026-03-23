package com.classicsage.mq.consumer;

import com.classicsage.mq.constant.MqConstants;
import com.classicsage.service.AgentService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Multi-Agent 异步分析消费者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentAnalyzeConsumer {

    private final AgentService agentService;

    @RabbitListener(queues = MqConstants.QUEUE_AGENT_ANALYZE)
    public void onMessage(Map<String, Object> body, Channel channel, Message rawMessage) {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();
        try {
            String taskId = (String) body.get("taskId");
            String question = (String) body.get("question");
            String ownerKey = (String) body.getOrDefault("ownerKey", "");
            log.info("[MQ-Agent] 处理任务 taskId={}, question={}", taskId, question);

            agentService.analyze(question, ownerKey);

            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("[MQ-Agent] 任务失败", e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (Exception ignore) {
            }
        }
    }
}
