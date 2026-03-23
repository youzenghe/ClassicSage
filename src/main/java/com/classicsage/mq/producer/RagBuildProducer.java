package com.classicsage.mq.producer;

import com.classicsage.mq.constant.MqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * RAG 索引构建消息生产者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RagBuildProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String ownerKey, String text, String source) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("ownerKey", ownerKey);
        msg.put("text", text);
        msg.put("source", source);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_RAG_BUILD, msg);
        log.info("[MQ] 发送 RAG 构建消息 ownerKey={}, source={}", ownerKey, source);
    }
}
