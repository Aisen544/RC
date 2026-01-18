package com.lv.rc.util;

import com.lv.rc.entity.Actor;
import com.lv.rc.entity.Director;
import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.ActorService;
import com.lv.rc.service.DirectorService;
import com.lv.rc.service.GenreService;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Neo4j 知识图谱数据导入工具
 */
@Slf4j
@Component
public class Neo4jDataImporter {

    @Autowired
    private MovieService movieService;

    @Autowired
    private DirectorService directorService;

    @Autowired
    private ActorService actorService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private Neo4jClient neo4jClient;

    /**
     * 清空 Neo4j 数据库
     */
    public void clearDatabase() {
        log.info("清空 Neo4j 数据库...");
        
        // 删除所有节点和关系
        String cypher = "MATCH (n) DETACH DELETE n";
        neo4jClient.query(cypher).run();
        
        log.info("Neo4j 数据库已清空");
    }

    /**
     * 导入所有数据到 Neo4j
     */
    public void importAll() {
        log.info("开始导入数据到 Neo4j 知识图谱...");
        
        try {
            // Step 1: 导入电影节点
            importMovies();
            
            // Step 2: 导入导演节点和关系
            importDirectors();
            
            // Step 3: 导入演员节点和关系
            importActors();
            
            // Step 4: 导入类型节点和关系
            importGenres();
            
            log.info("Neo4j 知识图谱数据导入完成！");
        } catch (Exception e) {
            log.error("导入数据失败", e);
            throw new RuntimeException("导入数据失败", e);
        }
    }

    /**
     * 导入电影节点
     */
    private void importMovies() {
        log.info("导入电影节点...");
        
        List<Movie> movies = movieService.findAll();
        int count = 0;
        
        for (Movie movie : movies) {
            String cypher = """
                MERGE (m:Movie {id: $id})
                SET m.title = $title,
                    m.rating = $rating,
                    m.releaseDate = $releaseDate,
                    m.overview = $overview
                """;
            
            neo4jClient.query(cypher)
                .bind(movie.getId()).to("id")
                .bind(movie.getTitle()).to("title")
                .bind(movie.getRating() != null ? movie.getRating().doubleValue() : null).to("rating")
                .bind(movie.getReleaseDate() != null ? movie.getReleaseDate().toString() : null).to("releaseDate")
                .bind(movie.getOverview()).to("overview")
                .run();
            
            count++;
        }
        
        log.info("导入电影节点完成，共 {} 部电影", count);
    }

    /**
     * 导入导演节点和关系
     */
    private void importDirectors() {
        log.info("导入导演节点和关系...");
        
        List<Movie> movies = movieService.findAll();
        int directorCount = 0;
        int relationCount = 0;
        
        for (Movie movie : movies) {
            List<String> directorNames = movie.getDirectors();
            
            if (directorNames != null && !directorNames.isEmpty()) {
                for (String directorName : directorNames) {
                    // 创建或更新导演节点
                    String directorCypher = """
                        MERGE (d:Director {name: $name})
                        SET d.name = $name
                        """;
                    
                    neo4jClient.query(directorCypher)
                        .bind(directorName).to("name")
                        .run();
                    
                    directorCount++;
                    
                    // 创建电影-导演关系
                    String relationCypher = """
                        MATCH (m:Movie {id: $movieId})
                        MATCH (d:Director {name: $directorName})
                        MERGE (m)-[:DIRECTED_BY]->(d)
                        """;
                    
                    neo4jClient.query(relationCypher)
                        .bind(movie.getId()).to("movieId")
                        .bind(directorName).to("directorName")
                        .run();
                    
                    relationCount++;
                }
            }
        }
        
        log.info("导入导演节点完成，共 {} 个导演，{} 个关系", directorCount, relationCount);
    }

    /**
     * 导入演员节点和关系
     */
    private void importActors() {
        log.info("导入演员节点和关系...");
        
        List<Movie> movies = movieService.findAll();
        int actorCount = 0;
        int relationCount = 0;
        
        for (Movie movie : movies) {
            List<String> actorNames = movie.getActors();
            
            if (actorNames != null && !actorNames.isEmpty()) {
                for (String actorName : actorNames) {
                    // 创建或更新演员节点
                    String actorCypher = """
                        MERGE (a:Actor {name: $name})
                        SET a.name = $name
                        """;
                    
                    neo4jClient.query(actorCypher)
                        .bind(actorName).to("name")
                        .run();
                    
                    actorCount++;
                    
                    // 创建电影-演员关系
                    String relationCypher = """
                        MATCH (m:Movie {id: $movieId})
                        MATCH (a:Actor {name: $actorName})
                        MERGE (m)-[:ACTED_BY]->(a)
                        """;
                    
                    neo4jClient.query(relationCypher)
                        .bind(movie.getId()).to("movieId")
                        .bind(actorName).to("actorName")
                        .run();
                    
                    relationCount++;
                }
            }
        }
        
        log.info("导入演员节点完成，共 {} 个演员，{} 个关系", actorCount, relationCount);
    }

    /**
     * 导入类型节点和关系
     */
    private void importGenres() {
        log.info("导入类型节点和关系...");
        
        List<Movie> movies = movieService.findAll();
        int genreCount = 0;
        int relationCount = 0;
        
        for (Movie movie : movies) {
            List<String> genreNames = movie.getGenres();
            
            if (genreNames != null && !genreNames.isEmpty()) {
                for (String genreName : genreNames) {
                    // 创建或更新类型节点
                    String genreCypher = """
                        MERGE (g:Genre {name: $name})
                        SET g.name = $name
                        """;
                    
                    neo4jClient.query(genreCypher)
                        .bind(genreName).to("name")
                        .run();
                    
                    genreCount++;
                    
                    // 创建电影-类型关系
                    String relationCypher = """
                        MATCH (m:Movie {id: $movieId})
                        MATCH (g:Genre {name: $genreName})
                        MERGE (m)-[:BELONGS_TO]->(g)
                        """;
                    
                    neo4jClient.query(relationCypher)
                        .bind(movie.getId()).to("movieId")
                        .bind(genreName).to("genreName")
                        .run();
                    
                    relationCount++;
                }
            }
        }
        
        log.info("导入类型节点完成，共 {} 个类型，{} 个关系", genreCount, relationCount);
    }

    /**
     * 获取 Neo4j 统计信息
     */
    public void getStatistics() {
        log.info("=== Neo4j 统计信息 ===");
        
        // 统计各类节点数量
        String movieCountCypher = "MATCH (m:Movie) RETURN count(m) as count";
        Long movieCount = neo4jClient.query(movieCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("电影节点数量: {}", movieCount);
        
        String directorCountCypher = "MATCH (d:Director) RETURN count(d) as count";
        Long directorCount = neo4jClient.query(directorCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("导演节点数量: {}", directorCount);
        
        String actorCountCypher = "MATCH (a:Actor) RETURN count(a) as count";
        Long actorCount = neo4jClient.query(actorCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("演员节点数量: {}", actorCount);
        
        String genreCountCypher = "MATCH (g:Genre) RETURN count(g) as count";
        Long genreCount = neo4jClient.query(genreCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("类型节点数量: {}", genreCount);
        
        // 统计各类关系数量
        String directedByCountCypher = "MATCH ()-[:DIRECTED_BY]->() RETURN count(*) as count";
        Long directedByCount = neo4jClient.query(directedByCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("导演关系数量: {}", directedByCount);
        
        String actedByCountCypher = "MATCH ()-[:ACTED_BY]->() RETURN count(*) as count";
        Long actedByCount = neo4jClient.query(actedByCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("演员关系数量: {}", actedByCount);
        
        String belongsToCountCypher = "MATCH ()-[:BELONGS_TO]->() RETURN count(*) as count";
        Long belongsToCount = neo4jClient.query(belongsToCountCypher).fetchAs(Long.class).one().orElse(0L);
        log.info("类型关系数量: {}", belongsToCount);
        
        log.info("===================");
    }
}