package com.lv.rc.algorithm;

import com.lv.rc.entity.Rating;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 基于物品的协同过滤算法
 * 核心思想：给用户推荐与用户喜欢的电影相似的其他电影
 */
@Slf4j
@Component
public class ItemBasedCF {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private ItemSimilarityMatrixService itemSimilarityMatrixService;

    /**
     * 为用户推荐电影
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的电影列表 (movieId -> predictedRating)，按预测评分降序排列
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 推荐电影", userId);

        // 获取用户历史评分记录
        List<Rating> userRatings = ratingService.findByUserId(userId);
        if (userRatings.isEmpty()) {
            log.warn("用户 {} 没有评分记录", userId);
            return new ArrayList<>();
        }

        // 提取用户已评分的电影ID集合，用于过滤
        Set<Integer> ratedMovieIds = userRatings.stream()
            .map(Rating::getMovieId)
            .collect(Collectors.toSet());

        // 获取物品相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = itemSimilarityMatrixService.computeSimilarityMatrix();

        // 存储预测评分：<电影ID, 预测评分>
        Map<Integer, Double> predictedRatings = new HashMap<>();

        // 遍历用户评分过的每部电影
        for (Integer ratedMovieId : ratedMovieIds) {

            Map<Integer, Double> similarMovies = similarityMatrix.getOrDefault(ratedMovieId, new HashMap<>());

            // 遍历所有相似电影
            for (Map.Entry<Integer, Double> entry : similarMovies.entrySet()) {
                Integer similarMovieId = entry.getKey();
                double similarity = entry.getValue();

                if (ratedMovieIds.contains(similarMovieId)) {
                    continue;
                }

                // 获取用户对当前电影的评分
                double userRating = userRatings.stream()
                    .filter(r -> r.getMovieId().equals(ratedMovieId))
                    .findFirst()
                    .map(r -> r.getRating().doubleValue())
                    .orElse(0.0);

                // 累加预测评分：预测评分 = Σ(用户评分 × 相似度)
                predictedRatings.merge(similarMovieId, userRating * similarity, Double::sum);
            }
        }

        // 按预测评分降序排序，返回Top-N推荐结果
        return predictedRatings.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }

    /**
     * 从相似度矩阵中查找与目标电影最相似的Top-N电影
     * @param movieId 电影ID
     * @param topN 返回前N个相似电影
     * @return 相似的电影列表 (movieId -> similarity)，按相似度降序排列
     */
    public List<Map.Entry<Integer, Double>> getSimilarMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相似的电影", movieId);

        // 获取物品相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = itemSimilarityMatrixService.computeSimilarityMatrix();
        Map<Integer, Double> similarMovies = similarityMatrix.getOrDefault(movieId, new HashMap<>());

        return similarMovies.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }
}
