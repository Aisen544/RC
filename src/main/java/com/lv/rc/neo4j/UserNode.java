package com.lv.rc.neo4j;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

/**
 * Neo4j 用户节点
 */
@Node("User")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("userId")
    private Integer userId;

    @Property("username")
    private String username;

    @Property("email")
    private String email;

    public UserNode(Integer userId, String username) {
        this.userId = userId;
        this.username = username;
    }
}