package com.classicsage.mq.consumer;

import com.classicsage.engine.TripleParser;
import com.classicsage.mq.constant.MqConstants;
import com.classicsage.service.DiyBookService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * DeepSeek 关系生成消费者
 *
 * <p>处理 DIY 网络模式异步生成请求。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekRelationConsumer {

    private final TripleParser tripleParser;
    private final DiyBookService diyBookService;

    @RabbitListener(queues = MqConstants.QUEUE_DEEPSEEK_RELATION)
    public void onMessage(Map<String, Object> body, Channel channel, Message rawMessage) {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();
        try {
            String taskId = (String) body.get("taskId");
            String bookName = (String) body.get("bookName");
            String ownerKey = (String) body.getOrDefault("ownerKey", null);
            log.info("[MQ-DeepSeek] 处理关系生成 taskId={}, bookName={}", taskId, bookName);

            List<TripleParser.Triple> triples = tripleParser.generateFromBookName(bookName);
            if (!triples.isEmpty()) {
                diyBookService.saveTriples(bookName, triples, "NETWORK", ownerKey);
            }
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("[MQ-DeepSeek] 失败", e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (Exception ignore) {
            }
        }
    }
}
