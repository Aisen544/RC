package com.lv.rc.algorithm;

import com.lv.rc.entity.Movie;
import com.lv.rc.entity.Rating;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 新片推荐算法
 * 基于用户历史偏好（导演、演员、类型）匹配新片
 */
@Slf4j
@Component
public class NewMovieRecommendation {

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    @Value("${rc.recommendation.new-movie.max-recommendations:10}")
    private int maxRecommendations;

    /**
     * 用户偏好特征
     */
    private static class UserPreferences {
        Set<String> preferredDirectors = new HashSet<>();
        Set<String> preferredActors = new HashSet<>();
        Set<String> preferredGenres = new HashSet<>();

        public void addDirector(String director) {
            if (director != null && !director.isEmpty()) {
                preferredDirectors.add(director);
            }
        }

        public void addActor(String actor) {
            if (actor != null && !actor.isEmpty()) {
                preferredActors.add(actor);
            }
        }

        public void addGenre(String genre) {
            if (genre != null && !genre.isEmpty()) {
                preferredGenres.add(genre);
            }
        }
    }

    /**
     * 为用户推荐新片
     *
     * @param userId 用户ID
     * @param topN   推荐数量
     * @return 推荐电影列表
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 进行新片推荐", userId);

        // 1. 提取用户偏好
        UserPreferences preferences = extractUserPreferences(userId);

        if (preferences.preferredDirectors.isEmpty() &&
            preferences.preferredActors.isEmpty() &&
            preferences.preferredGenres.isEmpty()) {
            log.warn("用户 {} 没有历史偏好数据，返回热门新片", userId);
            return recommendPopularNewMovies(topN);
        }

        // 2. 获取最近30天内爬取的新片
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Movie> newMovies = movieService.findMoviesCrawledSince(since);

        if (newMovies.isEmpty()) {
            log.warn("最近30天没有新片数据，返回热门新片");
            return recommendPopularNewMovies(topN);
        }

        log.info("找到 {} 部新片", newMovies.size());

        // 3. 计算每部新片的匹配分数
        Map<Integer, Double> movieScores = new HashMap<>();
        for (Movie movie : newMovies) {
            double score = calculateMatchScore(preferences, movie);
            if (score > 0) {
                movieScores.put(movie.getId(), score);
            }
        }

        // 4. 按分数排序
        List<Map.Entry<Integer, Double>> recommendations = movieScores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(Math.min(topN, maxRecommendations))
            .collect(Collectors.toList());

        log.info("新片推荐完成，为用户 {} 推荐了 {} 部新片", userId, recommendations.size());
        return recommendations;
    }

    /**
     * 提取用户偏好特征
     *
     * @param userId 用户ID
     * @return 用户偏好
     */
    private UserPreferences extractUserPreferences(Integer userId) {
        UserPreferences preferences = new UserPreferences();

        // 获取用户评分最高的5部电影
        List<Rating> topRatings = ratingService.getTopRatingsByUser(userId, 5);

        log.info("用户 {} 评分最高的电影数: {}", userId, topRatings.size());

        for (Rating rating : topRatings) {
            Movie movie = movieService.findById(rating.getMovieId());
            if (movie != null) {
                // 添加导演偏好
                if (movie.getDirectors() != null) {
                    movie.getDirectors().forEach(preferences::addDirector);
                }

                // 添加演员偏好
                if (movie.getActors() != null) {
                    movie.getActors().forEach(preferences::addActor);
                }

                // 添加类型偏好
                if (movie.getGenres() != null) {
                    movie.getGenres().forEach(preferences::addGenre);
                }
            }
        }

        log.info("用户 {} 偏好 - 导演: {}, 演员: {}, 类型: {}",
            userId,
            preferences.preferredDirectors.size(),
            preferences.preferredActors.size(),
            preferences.preferredGenres.size());

        return preferences;
    }

    /**
     * 计算新片与用户偏好的匹配分数
     *
     * @param preferences 用户偏好
     * @param movie       电影
     * @return 匹配分数（0-1之间）
     */
    private double calculateMatchScore(UserPreferences preferences, Movie movie) {
        // 权重配置
        double directorWeight = 0.4;
        double actorWeight = 0.3;
        double genreWeight = 0.3;

        // 计算导演匹配分数
        double directorScore = calculateDirectorMatch(preferences, movie);

        // 计算演员匹配分数
        double actorScore = calculateActorMatch(preferences, movie);

        // 计算类型匹配分数
        double genreScore = calculateGenreMatch(preferences, movie);

        // 加权求和
        double totalScore = directorScore * directorWeight +
                          actorScore * actorWeight +
                          genreScore * genreWeight;

        log.debug("电影 {} 匹配分数 - 导演: {}, 演员: {}, 类型: {}, 总分: {}",
            movie.getTitle(), directorScore, actorScore, genreScore, totalScore);

        return totalScore;
    }

    /**
     * 计算导演匹配分数
     *
     * @param preferences 用户偏好
     * @param movie       电影
     * @return 匹配分数（0-1之间）
     */
    private double calculateDirectorMatch(UserPreferences preferences, Movie movie) {
        if (movie.getDirectors() == null || movie.getDirectors().isEmpty()) {
            return 0.0;
        }

        int matchCount = 0;
        for (String director : movie.getDirectors()) {
            if (preferences.preferredDirectors.contains(director)) {
                matchCount++;
            }
        }

        // 匹配比例
        return (double) matchCount / movie.getDirectors().size();
    }

    /**
     * 计算演员匹配分数
     *
     * @param preferences 用户偏好
     * @param movie       电影
     * @return 匹配分数（0-1之间）
     */
    private double calculateActorMatch(UserPreferences preferences, Movie movie) {
        if (movie.getActors() == null || movie.getActors().isEmpty()) {
            return 0.0;
        }

        int matchCount = 0;
        for (String actor : movie.getActors()) {
            if (preferences.preferredActors.contains(actor)) {
                matchCount++;
            }
        }

        // 匹配比例
        return (double) matchCount / movie.getActors().size();
    }

    /**
     * 计算类型匹配分数
     *
     * @param preferences 用户偏好
     * @param movie       电影
     * @return 匹配分数（0-1之间）
     */
    private double calculateGenreMatch(UserPreferences preferences, Movie movie) {
        if (movie.getGenres() == null || movie.getGenres().isEmpty()) {
            return 0.0;
        }

        int matchCount = 0;
        for (String genre : movie.getGenres()) {
            if (preferences.preferredGenres.contains(genre)) {
                matchCount++;
            }
        }

        // 匹配比例
        return (double) matchCount / movie.getGenres().size();
    }

    /**
     * 返回热门新片（冷启动策略）
     *
     * @param topN 推荐数量
     * @return 推荐电影列表
     */
    private List<Map.Entry<Integer, Double>> recommendPopularNewMovies(int topN) {
        log.info("使用冷启动策略，返回热门新片");

        List<Movie> popularMovies = movieService.findPopularNewMovies(topN);

        return popularMovies.stream()
            .map(movie -> new AbstractMap.SimpleEntry<>(movie.getId(), movie.getRating().doubleValue()))
            .collect(Collectors.toList());
    }
}