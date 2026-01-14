package com.lv.rc.neo4j;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * Neo4j 类型节点
 */
@Node("Genre")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenreNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("genreId")
    private Integer genreId;

    @Property("name")
    private String name;

    @Property("description")
    private String description;

    public GenreNode(Integer genreId, String name) {
        this.genreId = genreId;
        this.name = name;
    }
}