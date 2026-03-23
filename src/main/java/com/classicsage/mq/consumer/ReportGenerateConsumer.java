package com.classicsage.mq.consumer;

import com.classicsage.mq.constant.MqConstants;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 报告生成消费者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportGenerateConsumer {

    @RabbitListener(queues = MqConstants.QUEUE_REPORT_GENERATE)
    public void onMessage(Map<String, Object> body, Channel channel, Message rawMessage) {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();
        try {
            String taskId = (String) body.get("taskId");
            String ownerKey = (String) body.get("ownerKey");
            log.info("[MQ-Report] 异步生成报告 taskId={}, ownerKey={}", taskId, ownerKey);
            // 异步生成逻辑可在此实现，本项目暂仅记录消息
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("[MQ-Report] 失败", e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (Exception ignore) {
            }
        }
    }
}
