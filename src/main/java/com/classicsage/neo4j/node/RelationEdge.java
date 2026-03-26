package com.classicsage.neo4j.node;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

/**
 * Neo4j 关系边
 *
 * @author classicsage
 */
@Data
@NoArgsConstructor
@RelationshipProperties
public class RelationEdge {

    @Id
    @GeneratedValue
    private Long id;

    /** 关系名（如「兄弟」「父亲」） */
    private String relation;

    /** 目标节点 */
    @TargetNode
    private PersonNode target;
}
