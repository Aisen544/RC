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
 * 基于用户历史偏好（导演、演员、类型）匹配新片；当新片窗口内无匹配或无数据时，融合全库热门中与偏好相近的历史影片。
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
     * @param userId 用户ID
     * @param topN   推荐数量
     * @return 推荐电影列表
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 进行新片推荐（含历史偏好融合）", userId);

        Set<Integer> ratedMovieIds = ratingService.findByUserId(userId).stream()
            .map(Rating::getMovieId)
            .collect(Collectors.toSet());

        UserPreferences preferences = extractUserPreferences(userId);

        if (isPreferenceEmpty(preferences)) {
            log.warn("用户 {} 没有历史偏好数据，返回热门新片", userId);
            return recommendPopularNewMovies(topN);
        }

        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Movie> newMovies = movieService.findMoviesCrawledSince(since);

        if (newMovies.isEmpty()) {
            log.warn("最近30天没有新片数据，尝试历史偏好融合");
            List<Map.Entry<Integer, Double>> historical = recommendHistoricalByPreferences(preferences, topN, ratedMovieIds);
            if (!historical.isEmpty()) {
                return historical;
            }
            return recommendPopularNewMovies(topN);
        }

        log.info("找到 {} 部新片候选", newMovies.size());

        Map<Integer, Double> movieScores = new HashMap<>();
        for (Movie movie : newMovies) {
            if (ratedMovieIds.contains(movie.getId())) {
                continue;
            }
            double score = calculateMatchScore(preferences, movie);
            if (score > 0) {
                movieScores.put(movie.getId(), score);
            }
        }

        if (!movieScores.isEmpty()) {
            List<Map.Entry<Integer, Double>> recommendations = movieScores.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(Math.min(topN, maxRecommendations))
                .collect(Collectors.toList());
            log.info("新片匹配完成，为用户 {} 输出 {} 部", userId, recommendations.size());
            return recommendations;
        }

        log.info("新片候选无有效匹配分，尝试历史库偏好融合");
        List<Map.Entry<Integer, Double>> historical = recommendHistoricalByPreferences(preferences, topN, ratedMovieIds);
        if (!historical.isEmpty()) {
            return historical;
        }

        return recommendPopularNewMovies(topN);
    }

    private static boolean isPreferenceEmpty(UserPreferences p) {
        return p.preferredDirectors.isEmpty()
            && p.preferredActors.isEmpty()
            && p.preferredGenres.isEmpty();
    }

    /**
     * 从全库热门候选中选取与用户偏好匹配的历史影片（用于与新片推荐衔接融合）。
     */
    private List<Map.Entry<Integer, Double>> recommendHistoricalByPreferences(
        UserPreferences preferences,
        int topN,
        Set<Integer> excludeIds
    ) {
        int poolSize = Math.max(100, topN * 15);
        List<Movie> shallow = movieService.findPopularMovies(poolSize);
        if (shallow.isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> ids = shallow.stream()
            .map(Movie::getId)
            .filter(id -> !excludeIds.contains(id))
            .collect(Collectors.toList());
        List<Movie> pool = movieService.findByIds(ids);
        Map<Integer, Double> scores = new HashMap<>();
        for (Movie movie : pool) {
            double score = calculateMatchScore(preferences, movie);
            if (score > 0) {
                scores.put(movie.getId(), score);
            }
        }
        return scores.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(Math.min(topN, maxRecommendations))
            .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue()))
            .collect(Collectors.toList());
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