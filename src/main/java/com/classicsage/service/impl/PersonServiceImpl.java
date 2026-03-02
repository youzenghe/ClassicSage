package com.classicsage.service.impl;

import com.classicsage.common.constant.CommonConstants;
import com.classicsage.dto.response.GraphData;
import com.classicsage.entity.Person;
import com.classicsage.entity.Relation;
import com.classicsage.mapper.PersonMapper;
import com.classicsage.mapper.RelationMapper;
import com.classicsage.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 人物服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonMapper personMapper;
    private final RelationMapper relationMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @SuppressWarnings("unchecked")
    public List<Person> listByBook(String bookCode) {
        String cacheKey = CommonConstants.CACHE_PERSON + "list:" + bookCode;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List<?>) {
            return (List<Person>) cached;
        }
        List<Person> list = personMapper.listByBook(bookCode);
        redisTemplate.opsForValue().set(cacheKey, list, CommonConstants.TTL_PERSON, TimeUnit.SECONDS);
        return list;
    }

    @Override
    public List<Person> searchByName(String bookCode, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }
        return personMapper.searchByName(bookCode, keyword.trim());
    }

    @Override
    public Person getDetail(String bookCode, String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return personMapper.selectByBookAndName(bookCode, name);
    }

    @Override
    public String getProfileHtml(String bookCode, String name) {
        String cacheKey = CommonConstants.CACHE_PROFILE + bookCode + ":" + name;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof String s && !s.isEmpty()) {
            return s;
        }
        Person person = personMapper.selectByBookAndName(bookCode, name);
        String html = person != null && person.getProfileHtml() != null
                ? person.getProfileHtml()
                : "<dd>暂无相关资料</dd>";
        redisTemplate.opsForValue().set(cacheKey, html, CommonConstants.TTL_PROFILE, TimeUnit.SECONDS);
        return html;
    }

    @Override
    public List<Person> listByDiyUuid(String uuid) {
        return personMapper.listByDiyUuid(uuid);
    }

    @Override
    public GraphData getRelatedGraph(String bookCode, String name) {
        List<Relation> relations = relationMapper.listRelatedTo(bookCode, name);
        Map<String, Integer> nameIndex = new LinkedHashMap<>();
        List<GraphData.Node> nodes = new ArrayList<>();
        List<GraphData.Link> links = new ArrayList<>();

        for (Relation rel : relations) {
            String src = rel.getSourceName();
            String tgt = rel.getTargetName();
            if (!nameIndex.containsKey(src)) {
                nameIndex.put(src, nodes.size());
                Person p = personMapper.selectByBookAndName(bookCode, src);
                nodes.add(buildNode(src, p));
            }
            if (!nameIndex.containsKey(tgt)) {
                nameIndex.put(tgt, nodes.size());
                Person p = personMapper.selectByBookAndName(bookCode, tgt);
                nodes.add(buildNode(tgt, p));
            }
            links.add(GraphData.Link.builder()
                    .source(nameIndex.get(src))
                    .target(nameIndex.get(tgt))
                    .value(rel.getRelationType())
                    .build());
        }

        return GraphData.builder().data(nodes).links(links).build();
    }

    private GraphData.Node buildNode(String name, Person p) {
        return GraphData.Node.builder()
                .name(name)
                .category(p != null && p.getCategoryIndex() != null ? p.getCategoryIndex() : 0)
                .categoryName(p != null ? p.getCategory() : null)
                .imageUrl(p != null ? p.getImageUrl() : null)
                .build();
    }
}
