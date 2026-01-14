package com.lv.rc;

import com.lv.rc.entity.Movie;
import com.lv.rc.entity.Rating;
import com.lv.rc.entity.User;
import com.lv.rc.service.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * Service 层功能测试
 */
@Slf4j
@SpringBootTest
public class ServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private GenreService genreService;

    /**
     * 测试用户服务
     */
    @Test
    public void testUserService() {
        log.info("========== 测试 UserService ==========");

        // 查询所有用户
        List<User> users = userService.findAll();
        log.info("用户总数: {}", users.size());

        if (!users.isEmpty()) {
            // 查询第一个用户
            User user = users.get(0);
            log.info("用户信息: ID={}, 用户名={}, 邮箱={}", user.getId(), user.getUsername(), user.getEmail());

            // 根据ID查询用户
            User foundUser = userService.findById(user.getId());
            log.info("根据ID查询用户: {}", foundUser != null ? "成功" : "失败");
        }

        log.info("UserService 测试完成");
    }

    /**
     * 测试电影服务
     */
    @Test
    public void testMovieService() {
        log.info("========== 测试 MovieService ==========");

        // 查询所有电影
        List<Movie> movies = movieService.findAll();
        log.info("电影总数: {}", movies.size());

        if (!movies.isEmpty()) {
            // 查询热门电影
            List<Movie> popularMovies = movieService.findPopularMovies(5);
            log.info("热门电影 Top 5:");
            popularMovies.forEach(m -> log.info("  - {} (评分: {}, 评分人数: {})",
                m.getTitle(), m.getRating(), m.getRatingCount()));

            // 查询最新电影
            List<Movie> latestMovies = movieService.findLatestMovies(5);
            log.info("最新电影 Top 5:");
            latestMovies.forEach(m -> log.info("  - {} (上映日期: {})",
                m.getTitle(), m.getReleaseDate()));

            // 搜索电影
            List<Movie> searchResults = movieService.search("肖申克");
            log.info("搜索'肖申克'结果: {} 部", searchResults.size());
        }

        log.info("MovieService 测试完成");
    }

    /**
     * 测试评分服务
     */
    @Test
    public void testRatingService() {
        log.info("========== 测试 RatingService ==========");

        // 获取所有用户
        List<User> users = userService.findAll();

        if (!users.isEmpty()) {
            Integer userId = users.get(0).getId();

            // 查询用户的所有评分
            List<Rating> ratings = ratingService.findByUserId(userId);
            log.info("用户 {} 的评分数量: {}", userId, ratings.size());

            // 获取用户评分统计
            RatingService.RatingStats stats = ratingService.getUserRatingStats(userId);
            log.info("用户评分统计: 总数={}, 平均值={}, 最大值={}, 最小值={}",
                stats.getTotalRatings(), stats.getAverageRating(),
                stats.getMaxRating(), stats.getMinRating());

            // 获取用户最高评分
            List<Rating> topRatings = ratingService.getTopRatingsByUser(userId, 5);
            log.info("用户最高评分 Top 5:");
            topRatings.forEach(r -> {
                Movie movie = movieService.findById(r.getMovieId());
                log.info("  - {} (评分: {})", movie != null ? movie.getTitle() : "未知", r.getRating());
            });
        }

        log.info("RatingService 测试完成");
    }

    /**
     * 测试类型服务
     */
    @Test
    public void testGenreService() {
        log.info("========== 测试 GenreService ==========");

        // 查询所有类型
        List<com.lv.rc.entity.Genre> genres = genreService.findAll();
        log.info("类型总数: {}", genres.size());
        genres.forEach(g -> log.info("  - {}: {}", g.getId(), g.getName()));

        log.info("GenreService 测试完成");
    }

    /**
     * 综合测试
     */
    @Test
    public void testAllServices() {
        log.info("========== 综合测试所有 Service ==========");

        try {
            testUserService();
            log.info("");
            testMovieService();
            log.info("");
            testRatingService();
            log.info("");
            testGenreService();
            log.info("");
            log.info("========== 所有测试通过 ==========");
        } catch (Exception e) {
            log.error("测试失败", e);
            throw e;
        }
    }
}