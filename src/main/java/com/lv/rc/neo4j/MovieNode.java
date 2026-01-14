package com.lv.rc.neo4j;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Neo4j 电影节点
 */
@Node("Movie")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieNode {

    @Id
    @GeneratedValue
    private Long id;

    @Property("movieId")
    private Integer movieId;

    @Property("title")
    private String title;

    @Property("releaseDate")
    private LocalDate releaseDate;

    @Property("rating")
    private Double rating;

    @Property("source")
    private String source;

    @Relationship(type = "DIRECTED_BY", direction = Relationship.Direction.OUTGOING)
    private Set<DirectorNode> directors = new HashSet<>();

    @Relationship(type = "ACTED_BY", direction = Relationship.Direction.OUTGOING)
    private Set<ActorNode> actors = new HashSet<>();

    @Relationship(type = "BELONGS_TO", direction = Relationship.Direction.OUTGOING)
    private Set<GenreNode> genres = new HashSet<>();

    public MovieNode(Integer movieId, String title, LocalDate releaseDate, Double rating, String source) {
        this.movieId = movieId;
        this.title = title;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.source = source;
    }
}