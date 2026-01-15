package com.lv.rc.algorithm;

import com.lv.rc.entity.Rating;
import com.lv.rc.service.MovieService;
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
    private MovieService movieService;

    /**
     * 余弦相似度计算
     * @param ratingsA 电影A的评分列表
     * @param ratingsB 电影B的评分列表
     * @return 相似度（0-1之间）
     */
    public double cosineSimilarity(Map<Integer, Double> ratingsA, Map<Integer, Double> ratingsB) {
        // 找到共同评分的用户
        Set<Integer> commonUsers = new HashSet<>(ratingsA.keySet());
        commonUsers.retainAll(ratingsB.keySet());

        if (commonUsers.isEmpty()) {
            return 0.0;
        }

        // 计算点积
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (Integer userId : commonUsers) {
            double ratingA = ratingsA.get(userId);
            double ratingB = ratingsB.get(userId);

            dotProduct += ratingA * ratingB;
            normA += ratingA * ratingA;
            normB += ratingB * ratingB;
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 计算电影相似度矩阵
     * @return 电影相似度矩阵 (movieId -> (movieId -> similarity))
     */
    public Map<Integer, Map<Integer, Double>> computeSimilarityMatrix() {
        log.info("开始计算电影相似度矩阵...");

        // 获取所有电影
        List<Integer> movieIds = movieService.getAllMovieIds();
        if (movieIds.isEmpty()) {
            log.warn("没有电影数据");
            return new HashMap<>();
        }

        // 获取所有评分，按电影分组
        Map<Integer, List<Rating>> ratingsByMovie = new HashMap<>();
        List<Rating> allRatings = ratingService.findAll();
        for (Rating rating : allRatings) {
            ratingsByMovie.computeIfAbsent(rating.getMovieId(), k -> new ArrayList<>()).add(rating);
        }

        // 转换为 (movieId -> (userId -> rating)) 格式
        Map<Integer, Map<Integer, Double>> movieRatings = new HashMap<>();
        for (Map.Entry<Integer, List<Rating>> entry : ratingsByMovie.entrySet()) {
            Map<Integer, Double> userRatings = new HashMap<>();
            for (Rating rating : entry.getValue()) {
                userRatings.put(rating.getUserId(), rating.getRating().doubleValue());
            }
            movieRatings.put(entry.getKey(), userRatings);
        }

        // 计算相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = new HashMap<>();
        int totalPairs = movieIds.size() * (movieIds.size() - 1) / 2;
        int currentPair = 0;

        for (int i = 0; i < movieIds.size(); i++) {
            int movieIdA = movieIds.get(i);
            similarityMatrix.put(movieIdA, new HashMap<>());

            for (int j = i + 1; j < movieIds.size(); j++) {
                int movieIdB = movieIds.get(j);

                // 计算相似度
                double similarity = cosineSimilarity(
                    movieRatings.getOrDefault(movieIdA, new HashMap<>()),
                    movieRatings.getOrDefault(movieIdB, new HashMap<>())
                );

                // 双向存储相似度
                similarityMatrix.get(movieIdA).put(movieIdB, similarity);
                similarityMatrix.computeIfAbsent(movieIdB, k -> new HashMap<>()).put(movieIdA, similarity);

                currentPair++;
                if (currentPair % 100 == 0) {
                    log.debug("已计算 {}/{} 电影对", currentPair, totalPairs);
                }
            }
        }

        log.info("电影相似度矩阵计算完成，共计算 {} 部电影", movieIds.size());
        return similarityMatrix;
    }

    /**
     * 为用户推荐电影
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的电影列表 (movieId -> predictedRating)
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN) {
        log.info("为用户 {} 推荐电影", userId);

        // 获取用户评分过的电影
        List<Rating> userRatings = ratingService.findByUserId(userId);
        if (userRatings.isEmpty()) {
            log.warn("用户 {} 没有评分记录", userId);
            return new ArrayList<>();
        }

        // 获取用户评分过的电影ID集合
        Set<Integer> ratedMovieIds = userRatings.stream()
            .map(Rating::getMovieId)
            .collect(Collectors.toSet());

        // 计算相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = computeSimilarityMatrix();

        // 计算未评分电影的预测评分
        Map<Integer, Double> predictedRatings = new HashMap<>();

        for (Integer ratedMovieId : ratedMovieIds) {
            // 找到与当前电影相似的电影
            Map<Integer, Double> similarMovies = similarityMatrix.getOrDefault(ratedMovieId, new HashMap<>());

            for (Map.Entry<Integer, Double> entry : similarMovies.entrySet()) {
                Integer similarMovieId = entry.getKey();
                double similarity = entry.getValue();

                // 跳过用户已经评分的电影
                if (ratedMovieIds.contains(similarMovieId)) {
                    continue;
                }

                // 获取用户对当前电影的评分
                double userRating = userRatings.stream()
                    .filter(r -> r.getMovieId().equals(ratedMovieId))
                    .findFirst()
                    .map(r -> r.getRating().doubleValue())
                    .orElse(0.0);

                // 累加预测评分（加权平均）
                predictedRatings.merge(similarMovieId, userRating * similarity, Double::sum);
            }
        }

        // 按预测评分排序
        List<Map.Entry<Integer, Double>> recommendations = predictedRatings.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());

        log.info("为用户 {} 推荐了 {} 部电影", userId, recommendations.size());
        return recommendations;
    }

    /**
     * 获取与指定电影相似的电影
     * @param movieId 电影ID
     * @param topN 返回前N个相似电影
     * @return 相似的电影列表 (movieId -> similarity)
     */
    public List<Map.Entry<Integer, Double>> getSimilarMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相似的电影", movieId);

        Map<Integer, Map<Integer, Double>> similarityMatrix = computeSimilarityMatrix();
        Map<Integer, Double> similarMovies = similarityMatrix.getOrDefault(movieId, new HashMap<>());

        return similarMovies.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }
}