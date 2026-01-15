package com.lv.rc.service;

import com.lv.rc.entity.Movie;
import com.lv.rc.entity.Rating;

import java.util.List;

/**
 * 评分服务接口
 */
public interface RatingService {

    /**
     * 根据ID查询评分
     */
    Rating findById(Long id);

    /**
     * 查询用户对某部电影的评分
     */
    Rating findByUserAndMovie(Integer userId, Integer movieId);

    /**
     * 创建评分
     */
    Rating create(Rating rating);

    /**
     * 更新评分
     */
    Rating update(Rating rating);

    /**
     * 删除评分
     */
    boolean deleteById(Long id);

    /**
     * 查询某用户的所有评分
     */
    List<Rating> findByUserId(Integer userId);

    /**
     * 查询某电影的所有评分
     */
    List<Rating> findByMovieId(Integer movieId);

    /**
     * 查询所有评分
     */
    List<Rating> findAll();

    /**
     * 获取所有用户ID
     */
    List<Integer> getAllUserIds();

    /**
     * 获取用户评分最高的N部电影
     */
    List<Rating> getTopRatingsByUser(Integer userId, int limit);

    /**
     * 统计用户评分数量
     */
    int countByUserId(Integer userId);

    /**
     * 统计电影评分数量
     */
    int countByMovieId(Integer movieId);

    /**
     * 计算电影平均评分
     */
    Double getAverageRating(Integer movieId);

    /**
     * 用户提交评分
     */
    Rating rateMovie(Integer userId, Integer movieId, Double rating);

    /**
     * 删除用户对某部电影的评分
     */
    boolean deleteByUserAndMovie(Integer userId, Integer movieId);

    /**
     * 获取用户评分统计
     */
    RatingStats getUserRatingStats(Integer userId);

    /**
     * 评分统计信息
     */
    class RatingStats {
        private Integer userId;
        private Integer totalRatings;
        private Double averageRating;
        private Integer maxRating;
        private Integer minRating;

        public RatingStats(Integer userId, Integer totalRatings, Double averageRating, Integer maxRating, Integer minRating) {
            this.userId = userId;
            this.totalRatings = totalRatings;
            this.averageRating = averageRating;
            this.maxRating = maxRating;
            this.minRating = minRating;
        }

        // Getters
        public Integer getUserId() { return userId; }
        public Integer getTotalRatings() { return totalRatings; }
        public Double getAverageRating() { return averageRating; }
        public Integer getMaxRating() { return maxRating; }
        public Integer getMinRating() { return minRating; }
    }
}