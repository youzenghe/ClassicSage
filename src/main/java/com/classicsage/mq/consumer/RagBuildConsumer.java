package com.classicsage.mq.consumer;

import com.classicsage.engine.RagEngine;
import com.classicsage.mq.constant.MqConstants;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * RAG 索引构建消费者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RagBuildConsumer {

    private final RagEngine ragEngine;

    @RabbitListener(queues = MqConstants.QUEUE_RAG_BUILD)
    public void onMessage(Map<String, Object> body, Channel channel, Message rawMessage) {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();
        try {
            String ownerKey = (String) body.get("ownerKey");
            String text = (String) body.get("text");
            String source = (String) body.getOrDefault("source", "mq");

            log.info("[MQ-RAG] 收到构建请求 ownerKey={}, source={}, textLen={}",
                    ownerKey, source, text == null ? 0 : text.length());

            int chunkCount = ragEngine.buildIndex(ownerKey, text, source);
            log.info("[MQ-RAG] 构建完成 ownerKey={}, chunks={}", ownerKey, chunkCount);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("[MQ-RAG] 处理失败", e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (Exception ignore) {
            }
        }
    }
}
