package com.classicsage.service.impl;

import com.classicsage.common.constant.CommonConstants;
import com.classicsage.common.enums.BookCode;
import com.classicsage.common.enums.DiySourceType;
import com.classicsage.common.exception.BizException;
import com.classicsage.common.result.ResultCode;
import com.classicsage.engine.TripleParser;
import com.classicsage.entity.DiyBook;
import com.classicsage.entity.Person;
import com.classicsage.entity.Relation;
import com.classicsage.mapper.DiyBookMapper;
import com.classicsage.mapper.PersonMapper;
import com.classicsage.mapper.RelationMapper;
import com.classicsage.mq.producer.KgImportProducer;
import com.classicsage.mq.producer.RagBuildProducer;
import com.classicsage.service.DiyBookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 图谱 DIY 服务实现
 *
 * @author classicsage
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiyBookServiceImpl implements DiyBookService {

    private final DiyBookMapper diyBookMapper;
    private final PersonMapper personMapper;
    private final RelationMapper relationMapper;
    private final TripleParser tripleParser;
    private final KgImportProducer kgImportProducer;
    private final RagBuildProducer ragBuildProducer;

    @Override
    @Transactional
    public DiyBook generateFromBookName(String bookName, String ownerKey) {
        if (bookName == null || bookName.isBlank()) {
            throw new BizException(ResultCode.DIY_BOOK_NAME_EMPTY);
        }
        List<TripleParser.Triple> triples = tripleParser.generateFromBookName(bookName);
        if (triples.isEmpty()) {
            throw new BizException(ResultCode.DIY_RELATION_GENERATE_FAIL, "DeepSeek 未能生成有效关系");
        }
        return saveTriples(bookName, triples, DiySourceType.NETWORK.getCode(), ownerKey);
    }

    @Override
    @Transactional
    public DiyBook generateFromUpload(String originalText, String filename, String ownerKey) {
        if (originalText == null || originalText.isBlank()) {
            throw new BizException(ResultCode.DIY_FILE_EMPTY);
        }
        List<TripleParser.Triple> triples = tripleParser.extractFromText(originalText);
        if (triples.isEmpty()) {
            throw new BizException(ResultCode.DIY_RELATION_GENERATE_FAIL, "未能从原文抽取出关系");
        }
        DiyBook diyBook = saveTriples(filename, triples, DiySourceType.UPLOAD.getCode(), ownerKey);

        // 上传模式：把原文也送进 RAG 索引构建队列
        ragBuildProducer.send(diyBook.getUuid(), originalText, filename);

        return diyBook;
    }

    @Override
    @Transactional
    public DiyBook saveTriples(String bookName, List<TripleParser.Triple> triples, String sourceType, String ownerKey) {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        // 1. 创建 DIY 元数据
        DiyBook diyBook = new DiyBook()
                .setUuid(uuid)
                .setBookName(bookName)
                .setSourceType(sourceType)
                .setStatus("PROCESSING")
                .setOwnerKey(ownerKey);
        diyBookMapper.insert(diyBook);

        // 2. 提取去重人物
        Map<String, String> personCategoryMap = new LinkedHashMap<>();
        for (TripleParser.Triple t : triples) {
            personCategoryMap.putIfAbsent(t.getSource(), t.getSourceCategory());
            personCategoryMap.putIfAbsent(t.getTarget(), t.getTargetCategory());
        }

        // 3. 批量插入人物
        Map<String, Long> personIdMap = new HashMap<>();
        int idx = 0;
        Map<String, Integer> categoryIndex = new HashMap<>();
        for (Map.Entry<String, String> entry : personCategoryMap.entrySet()) {
            String name = entry.getKey();
            String category = entry.getValue();
            int catIdx = categoryIndex.computeIfAbsent(category, k -> categoryIndex.size());
            Person person = new Person()
                    .setBookCode(BookCode.DIY.getCode())
                    .setName(name)
                    .setCategory(category)
                    .setCategoryIndex(catIdx)
                    .setDiyUuid(uuid);
            personMapper.insert(person);
            personIdMap.put(name, person.getId());
            idx++;
        }

        // 4. 批量插入关系
        int relCount = 0;
        for (TripleParser.Triple t : triples) {
            Long sId = personIdMap.get(t.getSource());
            Long tId = personIdMap.get(t.getTarget());
            if (sId == null || tId == null) {
                continue;
            }
            Relation relation = new Relation()
                    .setBookCode(BookCode.DIY.getCode())
                    .setSourceId(sId)
                    .setSourceName(t.getSource())
                    .setTargetId(tId)
                    .setTargetName(t.getTarget())
                    .setRelationType(t.getRelation())
                    .setRelationOriginal(t.getRelation())
                    .setDiyUuid(uuid);
            relationMapper.insert(relation);
            relCount++;
        }

        // 5. 更新 DIY 元数据
        diyBook.setStatus("SUCCESS");
        diyBook.setPersonCount(idx);
        diyBook.setRelationCount(relCount);
        diyBookMapper.updateById(diyBook);

        // 6. 异步同步到 Neo4j
        kgImportProducer.sendDiyImport(uuid);

        log.info("[DIY] 图谱创建成功 uuid={}, book={}, persons={}, relations={}", uuid, bookName, idx, relCount);
        return diyBook;
    }

    @Override
    public DiyBook getByUuid(String uuid) {
        return diyBookMapper.selectByUuid(uuid);
    }

    @Override
    public boolean checkExists(String bookName) {
        if (bookName == null || bookName.isBlank()) {
            return false;
        }
        return diyBookMapper.selectLatestByBookName(bookName) != null;
    }
}
