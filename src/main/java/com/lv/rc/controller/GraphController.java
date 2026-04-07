package com.lv.rc.controller;

import com.lv.rc.algorithm.KnowledgeGraphRecommendation;
import com.lv.rc.dto.Result;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.MovieService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱推荐控制器
 */
@Slf4j
@Api(tags = "知识图谱推荐")
@RestController
@RequestMapping("/api/graph")
public class GraphController {

    @Autowired
    private KnowledgeGraphRecommendation knowledgeGraphRecommendation;

    @Autowired
    private MovieService movieService;

    /**
     * 为用户推荐电影（基于知识图谱）
     */
    @ApiOperation("知识图谱推荐")
    @GetMapping("/recommend/{userId}")
    public Result<List<Movie>> recommendByGraph(
            @ApiParam("用户ID") @PathVariable Integer userId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN) {
        log.info("为用户 {} 进行知识图谱推荐，数量: {}", userId, topN);

        try {
            List<Map.Entry<Integer, Double>> recommendations = knowledgeGraphRecommendation.recommend(userId, topN);
            List<Movie> movies = moviesWithPriorityFromEntries(recommendations);
            return Result.success(movies, "知识图谱推荐成功");
        } catch (Exception e) {
            log.error("知识图谱推荐失败", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 获取与指定电影相关的电影（基于知识图谱）
     */
    @ApiOperation("获取相关电影")
    @GetMapping("/related/{movieId}")
    public Result<List<Movie>> getRelatedMovies(
            @ApiParam("电影ID") @PathVariable Integer movieId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN) {
        log.info("获取与电影 {} 相关的电影，数量: {}", movieId, topN);

        try {
            List<Map.Entry<Integer, Double>> relatedMovies = knowledgeGraphRecommendation.getRelatedMovies(movieId, topN);
            List<Movie> movies = moviesWithPriorityFromEntries(relatedMovies);
            return Result.success(movies, "获取相关电影成功");
        } catch (Exception e) {
            log.error("获取相关电影失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    private List<Movie> moviesWithPriorityFromEntries(List<Map.Entry<Integer, Double>> entries) {
        if (entries.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> ids = entries.stream().map(Map.Entry::getKey).collect(Collectors.toList());
        Map<Integer, Double> scoreById = entries.stream()
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Double::sum));
        List<Movie> movies = movieService.findByIds(ids);
        Map<Integer, Movie> byId = movies.stream().collect(Collectors.toMap(Movie::getId, m -> m, (a, b) -> a));
        List<Movie> ordered = new ArrayList<>();
        for (Integer id : ids) {
            Movie m = byId.get(id);
            if (m != null) {
                m.setPriority(scoreById.getOrDefault(id, 0.0));
                ordered.add(m);
            }
        }
        return ordered;
    }

    /**
     * 获取知识图谱统计信息
     */
    @ApiOperation("获取知识图谱统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getGraphStats() {
        log.info("获取知识图谱统计信息");

        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalMovies", movieService.count());
            stats.put("moviesWithDirectors", movieService.countMoviesWithDirectors());
            stats.put("moviesWithActors", movieService.countMoviesWithActors());
            stats.put("moviesWithGenres", movieService.countMoviesWithGenres());

            return Result.success(stats, "获取统计信息成功");
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}
