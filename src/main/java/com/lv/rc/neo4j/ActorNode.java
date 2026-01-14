package com.lv.rc.neo4j;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * Neo4j 演员节点
 */
@Node("Actor")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActorNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("actorId")
    private Integer actorId;

    @Property("name")
    private String name;

    @Property("birthDate")
    private String birthDate;

    @Property("nationality")
    private String nationality;

    @Property("gender")
    private String gender;

    public ActorNode(Integer actorId, String name) {
        this.actorId = actorId;
        this.name = name;
    }
}