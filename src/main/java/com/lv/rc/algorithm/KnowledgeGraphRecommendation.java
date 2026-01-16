package com.lv.rc.algorithm;

import com.lv.rc.entity.Movie;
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
     * @return 推荐的电影列表 (movieId -> score)
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 进行知识图谱推荐", userId);

        // 获取用户评分过的电影
        List<com.lv.rc.entity.Rating> userRatings = ratingService.findByUserId(userId);
        if (userRatings.isEmpty()) {
            log.warn("用户 {} 没有评分记录", userId);
            return new ArrayList<>();
        }

        // 获取用户评分过的电影ID集合
        Set<Integer> ratedMovieIds = userRatings.stream()
            .map(com.lv.rc.entity.Rating::getMovieId)
            .collect(Collectors.toSet());

        // 计算未评分电影的推荐分数
        Map<Integer, Double> recommendationScores = new HashMap<>();

        // 获取用户评分最高的5部电影
        List<com.lv.rc.entity.Rating> topRatings = userRatings.stream()
            .sorted((a, b) -> Double.compare(b.getRating().doubleValue(), a.getRating().doubleValue()))
            .limit(5)
            .collect(Collectors.toList());

        for (com.lv.rc.entity.Rating rating : topRatings) {
            int movieId = rating.getMovieId();
            double userScore = rating.getRating().doubleValue();

            // 获取电影详情
            Movie movie = movieService.findById(movieId);
            if (movie == null) continue;

            // 基于导演推荐（权重 0.4）
            List<Movie> directorMovies = findMoviesByDirector(movie.getDirectors());
            for (Movie m : directorMovies) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.4, Double::sum);
                }
            }

            // 基于演员推荐（权重 0.3）
            List<Movie> actorMovies = findMoviesByActor(movie.getActors());
            for (Movie m : actorMovies) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.3, Double::sum);
                }
            }

            // 基于类型推荐（权重 0.3）
            List<Movie> genreMovies = findMoviesByGenre(movie.getGenres());
            for (Movie m : genreMovies) {
                if (!ratedMovieIds.contains(m.getId())) {
                    recommendationScores.merge(m.getId(), userScore * 0.3, Double::sum);
                }
            }
        }

        // 按推荐分数排序
        List<Map.Entry<Integer, Double>> recommendations = recommendationScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());

        log.info("知识图谱推荐完成，为用户 {} 推荐了 {} 部电影", userId, recommendations.size());
        return recommendations;
    }

    /**
     * 查找指定导演的电影
     */
    private List<Movie> findMoviesByDirector(List<String> directors) {
        if (directors == null || directors.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有电影
        List<Movie> allMovies = movieService.findAll();

        // 筛选出包含指定导演的电影
        return allMovies.stream()
            .filter(movie -> {
                if (movie.getDirectors() == null) return false;
                return directors.stream().anyMatch(d -> movie.getDirectors().contains(d));
            })
            .collect(Collectors.toList());
    }

    /**
     * 查找指定演员的电影
     */
    private List<Movie> findMoviesByActor(List<String> actors) {
        if (actors == null || actors.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有电影
        List<Movie> allMovies = movieService.findAll();

        // 筛选出包含指定演员的电影
        return allMovies.stream()
            .filter(movie -> {
                if (movie.getActors() == null) return false;
                return actors.stream().anyMatch(a -> movie.getActors().contains(a));
            })
            .collect(Collectors.toList());
    }

    /**
     * 查找指定类型的电影
     */
    private List<Movie> findMoviesByGenre(List<String> genres) {
        if (genres == null || genres.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有电影
        List<Movie> allMovies = movieService.findAll();

        // 筛选出包含指定类型的电影
        return allMovies.stream()
            .filter(movie -> {
                if (movie.getGenres() == null) return false;
                return genres.stream().anyMatch(g -> movie.getGenres().contains(g));
            })
            .collect(Collectors.toList());
    }

    /**
     * 获取与指定电影相关的电影（基于知识图谱）
     * @param movieId 电影ID
     * @param topN 返回前N个相关电影
     * @return 相关的电影列表 (movieId -> score)
     */
    public List<Map.Entry<Integer, Double>> getRelatedMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相关的电影", movieId);

        // 获取电影详情
        Movie movie = movieService.findById(movieId);
        if (movie == null) {
            log.warn("电影 {} 不存在", movieId);
            return new ArrayList<>();
        }

        Map<Integer, Double> relatedScores = new HashMap<>();

        // 基于导演（权重 0.4）
        List<Movie> directorMovies = findMoviesByDirector(movie.getDirectors());
        for (Movie m : directorMovies) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.4, Double::sum);
            }
        }

        // 基于演员（权重 0.3）
        List<Movie> actorMovies = findMoviesByActor(movie.getActors());
        for (Movie m : actorMovies) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.3, Double::sum);
            }
        }

        // 基于类型（权重 0.3）
        List<Movie> genreMovies = findMoviesByGenre(movie.getGenres());
        for (Movie m : genreMovies) {
            if (!m.getId().equals(movieId)) {
                relatedScores.merge(m.getId(), 0.3, Double::sum);
            }
        }

        // 按相关分数排序
        return relatedScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }
}