package com.lv.rc.repository;

import com.lv.rc.neo4j.MovieNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 电影Neo4j Repository
 */
@Repository
public interface MovieRepository extends Neo4jRepository<MovieNode, Long> {

    /**
     * 根据电影ID查询
     */
    MovieNode findByMovieId(Integer movieId);

    /**
     * 根据标题模糊查询
     */
    List<MovieNode> findByTitleContaining(String title);

    /**
     * 查询指定电影相同导演的新电影
     */
    @Query("MATCH (m:Movie {movieId: $movieId})-[:DIRECTED_BY]->(director:Director) " +
           "MATCH (newMovie:Movie)-[:DIRECTED_BY]->(director) " +
           "WHERE newMovie.source = 'crawler' " +
           "RETURN newMovie LIMIT 10")
    List<MovieNode> findNewMoviesByDirector(@Param("movieId") Integer movieId);

    /**
     * 查询指定电影相同演员的新电影
     */
    @Query("MATCH (m:Movie {movieId: $movieId})-[:ACTED_BY]->(actor:Actor) " +
           "MATCH (newMovie:Movie)-[:ACTED_BY]->(actor) " +
           "WHERE newMovie.source = 'crawler' " +
           "RETURN newMovie LIMIT 10")
    List<MovieNode> findNewMoviesByActor(@Param("movieId") Integer movieId);

    /**
     * 查询指定电影相同类型的新电影
     */
    @Query("MATCH (m:Movie {movieId: $movieId})-[:BELONGS_TO]->(genre:Genre) " +
           "MATCH (newMovie:Movie)-[:BELONGS_TO]->(genre) " +
           "WHERE newMovie.source = 'crawler' " +
           "RETURN newMovie LIMIT 10")
    List<MovieNode> findNewMoviesByGenre(@Param("movieId") Integer movieId);

    /**
     * 查询相关电影（基于知识图谱）
     */
    @Query("MATCH (m:Movie {movieId: $movieId})-[:DIRECTED_BY|ACTED_BY|BELONGS_TO]->(related)<-[:DIRECTED_BY|ACTED_BY|BELONGS_TO]-(relatedMovie:Movie) " +
           "WHERE relatedMovie.movieId <> $movieId " +
           "RETURN relatedMovie LIMIT 20")
    List<MovieNode> findRelatedMovies(@Param("movieId") Integer movieId);

    /**
     * 执行自定义Cypher查询
     */
    @Query(value = "$cypher")
    List<Map<String, Object>> executeQuery(@Param("cypher") String cypher);

    /**
     * 创建电影节点
     */
    @Query("CREATE (m:Movie {movieId: $movieId, title: $title, releaseDate: $date, source: $source})")
    void createMovieNode(@Param("movieId") Integer movieId,
                         @Param("title") String title,
                         @Param("date") String date,
                         @Param("source") String source);

    /**
     * 创建导演关系
     */
    @Query("MERGE (d:Director {name: $name}) " +
           "WITH d MATCH (m:Movie {movieId: $movieId}) " +
           "CREATE (m)-[:DIRECTED_BY]->(d)")
    void createDirectorRelationship(@Param("movieId") Integer movieId, @Param("name") String name);

    /**
     * 创建演员关系
     */
    @Query("MERGE (a:Actor {name: $name}) " +
           "WITH a MATCH (m:Movie {movieId: $movieId}) " +
           "CREATE (m)-[:ACTED_BY]->(a)")
    void createActorRelationship(@Param("movieId") Integer movieId, @Param("name") String name);

    /**
     * 创建类型关系
     */
    @Query("MERGE (g:Genre {name: $name}) " +
           "WITH g MATCH (m:Movie {movieId: $movieId}) " +
           "CREATE (m)-[:BELONGS_TO]->(g)")
    void createGenreRelationship(@Param("movieId") Integer movieId, @Param("name") String name);
}