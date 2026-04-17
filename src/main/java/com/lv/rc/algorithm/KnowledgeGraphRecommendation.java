package com.lv.rc.algorithm;

import com.lv.rc.entity.Movie;
import com.lv.rc.entity.Rating;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于知识图谱的推荐算法
 * 核心思想：利用电影-导演-演员-类型的关系网络进行推荐
 */
@Slf4j
@Component
public class KnowledgeGraphRecommendation {

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    /**
     * 为用户推荐电影（基于知识图谱）
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的电影列表，每个元素为 (movieId -> score) 的键值对，按score降序排列
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 进行知识图谱推荐", userId);

        List<Rating> userRatings = ratingService.findByUserId(userId);
        if (userRatings.isEmpty()) {
            log.warn("用户 {} 没有评分记录", userId);
            return new ArrayList<>();
        }

        // 提取用户已评分的电影ID集合，用于后续过滤
        Set<Integer> ratedMovieIds = userRatings.stream()
            .map(Rating::getMovieId)
            .collect(Collectors.toSet());

        List<Movie> allMovies = movieService.findAll();

        Map<Integer, Double> recommendationScores = new HashMap<>();

        // 筛选用户评分最高的5部电影作为兴趣代表
        List<Rating> topRatings = userRatings.stream()
            .sorted((a, b) -> Double.compare(b.getRating().doubleValue(), a.getRating().doubleValue()))
            .limit(5)
            .collect(Collectors.toList());

        // 批量查询高评分电影的详细信息，并构建ID到Movie对象的映射
        List<Integer> topMovieIds = topRatings.stream()
            .map(Rating::getMovieId)
            .distinct()
            .collect(Collectors.toList());
        List<Movie> topMovies = movieService.findByIds(topMovieIds);
        Map<Integer, Movie> topById = topMovies.stream()
            .collect(Collectors.toMap(Movie::getId, m -> m, (a, b) -> a));

        // 遍历每部高评分电影，基于三个维度计算候选电影的推荐分数
        for (Rating rating : topRatings) {
            double userScore = rating.getRating().doubleValue();
            Movie movie = topById.get(rating.getMovieId());
            if (movie == null) {
                continue;
            }

            // 基于导演维度查找相似电影，权重0.4
            for (Movie m : findMoviesByDirector(allMovies, movie.getDirectors())) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.4, Double::sum);
                }
            }

            // 基于演员维度查找相似电影，权重0.3
            for (Movie m : findMoviesByActor(allMovies, movie.getActors())) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.3, Double::sum);
                }
            }

            // 基于类型维度查找相似电影，权重0.3
            for (Movie m : findMoviesByGenre(allMovies, movie.getGenres())) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.3, Double::sum);
                }
            }
        }

        // 按推荐分数降序排序，返回TopN个推荐结果
        List<Map.Entry<Integer, Double>> recommendations = recommendationScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());

        log.info("知识图谱推荐完成，为用户 {} 推荐了 {} 部电影", userId, recommendations.size());
        return recommendations;
    }

    /**
     * 查找与指定导演相关的电影
     *
     * @param allMovies 所有电影列表
     * @param directors 导演名称列表
     * @return 包含任一指定导演的电影列表，如果输入为空则返回空列表
     */
    private List<Movie> findMoviesByDirector(List<Movie> allMovies, List<String> directors) {
        if (directors == null || directors.isEmpty()) {
            return new ArrayList<>();
        }
        return allMovies.stream()
            .filter(movie -> movie.getDirectors() != null
                && directors.stream().anyMatch(d -> movie.getDirectors().contains(d)))
            .collect(Collectors.toList());
    }

    private List<Movie> findMoviesByActor(List<Movie> allMovies, List<String> actors) {
        if (actors == null || actors.isEmpty()) {
            return new ArrayList<>();
        }
        return allMovies.stream()
            .filter(movie -> movie.getActors() != null
                && actors.stream().anyMatch(a -> movie.getActors().contains(a)))
            .collect(Collectors.toList());
    }

    private List<Movie> findMoviesByGenre(List<Movie> allMovies, List<String> genres) {
        if (genres == null || genres.isEmpty()) {
            return new ArrayList<>();
        }
        return allMovies.stream()
            .filter(movie -> movie.getGenres() != null
                && genres.stream().anyMatch(g -> movie.getGenres().contains(g)))
            .collect(Collectors.toList());
    }

    /**
     * 获取与指定电影相关的电影（基于知识图谱）
     * @param movieId 电影ID
     * @param topN 返回前N个相关电影
     * @return 相关的电影列表，每个元素为 (movieId -> score) 的键值对，按score降序排列
     */
    public List<Map.Entry<Integer, Double>> getRelatedMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相关的电影", movieId);

        List<Movie> allMovies = movieService.findAll();
        Movie movie = allMovies.stream()
            .filter(m -> m.getId().equals(movieId))
            .findFirst()
            .orElse(null);
        if (movie == null) {
            log.warn("电影 {} 不存在", movieId);
            return new ArrayList<>();
        }

        Map<Integer, Double> relatedScores = new HashMap<>();

        // 基于导演维度计算相关度，权重0.4
        for (Movie m : findMoviesByDirector(allMovies, movie.getDirectors())) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.4, Double::sum);
            }
        }

        // 基于演员维度计算相关度，权重0.3
        for (Movie m : findMoviesByActor(allMovies, movie.getActors())) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.3, Double::sum);
            }
        }

        // 基于类型维度计算相关度，权重0.3
        for (Movie m : findMoviesByGenre(allMovies, movie.getGenres())) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.3, Double::sum);
            }
        }

        return relatedScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }
}
