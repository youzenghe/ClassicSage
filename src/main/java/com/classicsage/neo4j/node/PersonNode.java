package com.classicsage.neo4j.node;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.HashSet;
import java.util.Set;

/**
 * Neo4j 人物节点（弱化使用）
 *
 * <p>仅用于：复杂图遍历查询 + 给前端原生图数据格式。
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@Node("Person")
public class PersonNode {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    private String bookCode;

    private String category;

    @Relationship(type = "RELATION", direction = Relationship.Direction.OUTGOING)
    private Set<RelationEdge> relations = new HashSet<>();
}
