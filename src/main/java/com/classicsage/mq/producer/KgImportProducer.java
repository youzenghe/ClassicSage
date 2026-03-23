package com.classicsage.mq.producer;

import com.classicsage.mq.constant.MqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 知识图谱导入消息生产者
 *
 * <p>触发：DIY 图谱保存到 MySQL 后，发消息把数据同步到 Neo4j。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KgImportProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送 DIY 图谱同步到 Neo4j 的消息
     */
    public void sendDiyImport(String diyUuid) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("type", "DIY_SYNC");
        msg.put("uuid", diyUuid);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_KG_IMPORT, msg);
        log.info("[MQ] 发送 DIY 图谱同步消息 uuid={}", diyUuid);
    }

    /**
     * 发送书籍图谱同步到 Neo4j 的消息
     */
    public void sendBookSync(String bookCode) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("type", "BOOK_SYNC");
        msg.put("bookCode", bookCode);
        msg.put("timestamp", System.currentTimeMillis());
        rabbitTemplate.convertAndSend(MqConstants.EXCHANGE_BUSINESS, MqConstants.ROUTING_KEY_KG_IMPORT, msg);
        log.info("[MQ] 发送书籍图谱同步消息 bookCode={}", bookCode);
    }
}
