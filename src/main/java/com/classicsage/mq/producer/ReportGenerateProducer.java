package com.classicsage.mq.producer;

import com.classicsage.mq.constant.MqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 报告生成消息生产者
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReportGenerateProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String taskId, String ownerKey, String format) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("taskId", taskId);
        msg.put("ownerKey", ownerKey);
        msg.put("format", format);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_REPORT_GENERATE, msg);
        log.info("[MQ] 发送报告生成任务 taskId={}, ownerKey={}", taskId, ownerKey);
    }
}
