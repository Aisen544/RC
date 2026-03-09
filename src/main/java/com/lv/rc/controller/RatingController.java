package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Movie;
import com.lv.rc.entity.Rating;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评分控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieService movieService;

    /**
     * 安全类型转换方法 - Object转Integer
     */
    private Integer convertToInteger(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }

    /**
     * 安全类型转换方法 - Object转Double
     */
    private Double convertToDouble(Object value) {
        if (value == null) return null;
        if (value instanceof Number) return ((Number) value).doubleValue();
        return Double.parseDouble(value.toString());
    }

    /**
     * 提交评分
     * POST /api/ratings
     */
    @PostMapping
    public Result<Map<String, Object>> submitRating(@RequestBody Map<String, Object> request) {
        try {
            // 安全类型转换
            Integer userId = convertToInteger(request.get("userId"));
            Integer movieId = convertToInteger(request.get("movieId"));
            Double rating = convertToDouble(request.get("rating"));

            Rating created = ratingService.rateMovie(userId, movieId, rating);

            Map<String, Object> data = new HashMap<>();
            data.put("rating", created);

            // 获取更新后的电影信息
            Movie movie = movieService.findById(movieId);
            if (movie != null) {
                data.put("movieRating", movie.getRating());
                data.put("ratingCount", movie.getRatingCount());
            }

            return Result.success(data, "评分成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("提交评分失败", e);
            return Result.error("提交评分失败");
        }
    }

    /**
     * 获取用户的所有评分
     * GET /api/ratings/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public Result<List<Rating>> getUserRatings(@PathVariable Integer userId) {
        try {
            List<Rating> ratings = ratingService.findByUserId(userId);
            return Result.success(ratings);
        } catch (Exception e) {
            log.error("获取用户评分失败", e);
            return Result.error("获取用户评分失败");
        }
    }

    /**
     * 获取电影的所有评分
     * GET /api/ratings/movie/{movieId}
     */
    @GetMapping("/movie/{movieId}")
    public Result<List<Rating>> getMovieRatings(@PathVariable Integer movieId) {
        try {
            List<Rating> ratings = ratingService.findByMovieId(movieId);
            return Result.success(ratings);
        } catch (Exception e) {
            log.error("获取电影评分失败", e);
            return Result.error("获取电影评分失败");
        }
    }

    /**
     * 获取用户对某部电影的评分
     * GET /api/ratings/user/{userId}/movie/{movieId}
     */
    @GetMapping("/user/{userId}/movie/{movieId}")
    public Result<Rating> getUserRatingForMovie(
            @PathVariable Integer userId,
            @PathVariable Integer movieId) {
        try {
            Rating rating = ratingService.findByUserAndMovie(userId, movieId);
            if (rating == null) {
                return Result.error("未找到评分记录");
            }
            return Result.success(rating);
        } catch (Exception e) {
            log.error("获取评分失败", e);
            return Result.error("获取评分失败");
        }
    }

    /**
     * 获取用户评分统计
     * GET /api/ratings/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public Result<RatingService.RatingStats> getUserRatingStats(@PathVariable Integer userId) {
        try {
            RatingService.RatingStats stats = ratingService.getUserRatingStats(userId);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取用户评分统计失败", e);
            return Result.error("获取用户评分统计失败");
        }
    }

    /**
     * 获取用户最高评分
     * GET /api/ratings/user/{userId}/top?limit=10
     */
    @GetMapping("/user/{userId}/top")
    public Result<List<Map<String, Object>>> getUserTopRatings(
            @PathVariable Integer userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Rating> topRatings = ratingService.getTopRatingsByUser(userId, limit);

            List<Map<String, Object>> result = topRatings.stream().map(r -> {
                Map<String, Object> item = new HashMap<>();
                item.put("ratingId", r.getId());
                item.put("movieId", r.getMovieId());
                item.put("rating", r.getRating());
                item.put("timestamp", r.getTimestamp());

                // 获取电影信息
                Movie movie = movieService.findById(r.getMovieId());
                if (movie != null) {
                    item.put("movieTitle", movie.getTitle());
                    item.put("movieRating", movie.getRating());
                }

                return item;
            }).toList();

            return Result.success(result);
        } catch (Exception e) {
            log.error("获取用户最高评分失败", e);
            return Result.error("获取用户最高评分失败");
        }
    }

    /**
     * 删除评分
     * DELETE /api/ratings/user/{userId}/movie/{movieId}
     */
    @DeleteMapping("/user/{userId}/movie/{movieId}")
    public Result<Void> deleteRating(
            @PathVariable Integer userId,
            @PathVariable Integer movieId) {
        try {
            boolean deleted = ratingService.deleteByUserAndMovie(userId, movieId);
            if (deleted) {
                return Result.success(null, "删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除评分失败", e);
            return Result.error("删除评分失败");
        }
    }

    /**
     * 获取评分统计信息
     * GET /api/ratings/stats
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getRatingStats() {
        try {
            Map<String, Object> data = new HashMap<>();

            // 统计总评分数
            int totalRatings = 0;
            // 这里可以添加更多统计信息

            data.put("totalRatings", totalRatings);

            return Result.success(data);
        } catch (Exception e) {
            log.error("获取评分统计失败", e);
            return Result.error("获取评分统计失败");
        }
    }
}