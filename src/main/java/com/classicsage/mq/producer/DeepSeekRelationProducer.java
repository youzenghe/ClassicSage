package com.classicsage.mq.producer;

import com.classicsage.mq.constant.MqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * DeepSeek 关系生成消息生产者
 *
 * <p>用于 DIY 网络模式：用户输入书名后，把任务投递到队列异步生成关系。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekRelationProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String taskId, String bookName, String ownerKey) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("taskId", taskId);
        msg.put("bookName", bookName);
        msg.put("ownerKey", ownerKey);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_DEEPSEEK_RELATION, msg);
        log.info("[MQ] 发送 DeepSeek 关系生成任务 taskId={}, bookName={}", taskId, bookName);
    }
}
