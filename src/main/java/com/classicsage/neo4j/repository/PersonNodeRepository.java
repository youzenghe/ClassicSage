package com.classicsage.neo4j.repository;

import com.classicsage.neo4j.node.PersonNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Neo4j 人物节点 Repository
 *
 * @author classicsage
 */
public interface PersonNodeRepository extends Neo4jRepository<PersonNode, Long> {

    Optional<PersonNode> findByBookCodeAndName(String bookCode, String name);

    List<PersonNode> findByBookCode(String bookCode);

    /**
     * 多跳关系查询（兜底使用）
     */
    @Query("MATCH p=(a:Person {bookCode: $bookCode, name: $start})-[r*1..$depth]-(b:Person) RETURN p LIMIT 50")
    List<PersonNode> findByMultiHop(@Param("bookCode") String bookCode,
                                    @Param("start") String start,
                                    @Param("depth") int depth);
}
