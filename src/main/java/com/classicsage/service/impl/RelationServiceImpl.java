package com.classicsage.service.impl;

import com.classicsage.common.constant.CommonConstants;
import com.classicsage.dto.response.GraphData;
import com.classicsage.entity.Person;
import com.classicsage.entity.Relation;
import com.classicsage.mapper.PersonMapper;
import com.classicsage.mapper.RelationMapper;
import com.classicsage.service.RelationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 关系服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RelationServiceImpl implements RelationService {

    private final RelationMapper relationMapper;
    private final PersonMapper personMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public GraphData getFullGraph(String bookCode) {
        String cacheKey = CommonConstants.CACHE_GRAPH + bookCode;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof GraphData gd) {
            return gd;
        }
        GraphData graph = buildGraphFromMysql(bookCode, null);
        redisTemplate.opsForValue().set(cacheKey, graph, CommonConstants.TTL_GRAPH, TimeUnit.SECONDS);
        return graph;
    }

    @Override
    public GraphData getDiyGraph(String diyUuid) {
        String cacheKey = CommonConstants.CACHE_GRAPH + "diy:" + diyUuid;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof GraphData gd) {
            return gd;
        }
        GraphData graph = buildGraphFromMysql(null, diyUuid);
        redisTemplate.opsForValue().set(cacheKey, graph, CommonConstants.TTL_GRAPH, TimeUnit.SECONDS);
        return graph;
    }

    /**
     * 从 MySQL 装载完整图谱
     */
    private GraphData buildGraphFromMysql(String bookCode, String diyUuid) {
        List<Person> persons;
        List<Relation> relations;
        if (diyUuid != null) {
            persons = personMapper.listByDiyUuid(diyUuid);
            relations = relationMapper.listByDiyUuid(diyUuid);
        } else {
            persons = personMapper.listByBook(bookCode);
            relations = relationMapper.listByBook(bookCode);
        }

        Map<String, Integer> nameIndex = new LinkedHashMap<>();
        List<GraphData.Node> nodes = new ArrayList<>(persons.size());
        for (Person p : persons) {
            nameIndex.put(p.getName(), nodes.size());
            nodes.add(GraphData.Node.builder()
                    .name(p.getName())
                    .category(p.getCategoryIndex() == null ? 0 : p.getCategoryIndex())
                    .categoryName(p.getCategory())
                    .imageUrl(p.getImageUrl())
                    .build());
        }

        List<GraphData.Link> links = new ArrayList<>(relations.size());
        for (Relation r : relations) {
            Integer s = nameIndex.get(r.getSourceName());
            Integer t = nameIndex.get(r.getTargetName());
            if (s != null && t != null) {
                links.add(GraphData.Link.builder()
                        .source(s)
                        .target(t)
                        .value(r.getRelationType())
                        .build());
            }
        }
        return GraphData.builder().data(nodes).links(links).build();
    }

    @Override
    public List<Relation> listByBook(String bookCode) {
        return relationMapper.listByBook(bookCode);
    }

    @Override
    public List<Map<String, Object>> countByRelationType(String bookCode) {
        return relationMapper.countByRelationType(bookCode);
    }

    @Override
    @Transactional
    public int batchInsert(List<Relation> relations) {
        if (relations == null || relations.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Relation r : relations) {
            try {
                relationMapper.insert(r);
                count++;
            } catch (Exception e) {
                log.warn("[关系导入] 重复或失败: {} → {}, 关系={}", r.getSourceName(), r.getTargetName(), r.getRelationType());
            }
        }
        return count;
    }

    @Override
    public void evictGraphCache(String ownerKey) {
        redisTemplate.delete(CommonConstants.CACHE_GRAPH + ownerKey);
        redisTemplate.delete(CommonConstants.CACHE_GRAPH + "diy:" + ownerKey);
    }
}
