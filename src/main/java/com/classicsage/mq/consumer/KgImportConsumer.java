package com.classicsage.mq.consumer;

import com.classicsage.entity.Person;
import com.classicsage.entity.Relation;
import com.classicsage.mapper.PersonMapper;
import com.classicsage.mapper.RelationMapper;
import com.classicsage.mq.constant.MqConstants;
import com.classicsage.neo4j.repository.PersonNodeRepository;
import com.classicsage.neo4j.node.PersonNode;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 知识图谱导入消费者
 *
 * <p>从 MySQL 异步同步数据到 Neo4j（极简化使用）。
 *
 * @author classicsage
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KgImportConsumer {

    private final PersonMapper personMapper;
    private final RelationMapper relationMapper;
    private final PersonNodeRepository personNodeRepository;

    @RabbitListener(queues = MqConstants.QUEUE_KG_IMPORT)
    public void onMessage(Map<String, Object> body, Channel channel, Message rawMessage) {
        long deliveryTag = rawMessage.getMessageProperties().getDeliveryTag();
        try {
            String type = (String) body.get("type");
            log.info("[MQ-KG] 收到消息 type={}, body={}", type, body);

            if ("DIY_SYNC".equals(type)) {
                String uuid = (String) body.get("uuid");
                syncDiyToNeo4j(uuid);
            } else if ("BOOK_SYNC".equals(type)) {
                String bookCode = (String) body.get("bookCode");
                syncBookToNeo4j(bookCode);
            } else {
                log.warn("[MQ-KG] 未知消息类型: {}", type);
            }
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("[MQ-KG] 处理失败", e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (Exception ignore) {
            }
        }
    }

    private void syncDiyToNeo4j(String uuid) {
        List<Person> persons = personMapper.listByDiyUuid(uuid);
        List<Relation> relations = relationMapper.listByDiyUuid(uuid);
        sync(persons, relations);
    }

    private void syncBookToNeo4j(String bookCode) {
        List<Person> persons = personMapper.listByBook(bookCode);
        List<Relation> relations = relationMapper.listByBook(bookCode);
        sync(persons, relations);
    }

    private void sync(List<Person> persons, List<Relation> relations) {
        for (Person p : persons) {
            try {
                PersonNode node = personNodeRepository.findByBookCodeAndName(p.getBookCode(), p.getName())
                        .orElseGet(PersonNode::new);
                node.setBookCode(p.getBookCode());
                node.setName(p.getName());
                node.setCategory(p.getCategory());
                personNodeRepository.save(node);
            } catch (Exception e) {
                log.warn("[Neo4j 同步] 人物失败 {}: {}", p.getName(), e.getMessage());
            }
        }
        log.info("[Neo4j 同步] 完成 persons={} relations={}", persons.size(), relations.size());
    }
}
