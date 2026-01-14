package com.lv.rc.neo4j;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * Neo4j 导演节点
 */
@Node("Director")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectorNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("directorId")
    private Integer directorId;

    @Property("name")
    private String name;

    @Property("birthDate")
    private String birthDate;

    @Property("nationality")
    private String nationality;

    public DirectorNode(Integer directorId, String name) {
        this.directorId = directorId;
        this.name = name;
    }
}