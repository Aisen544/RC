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
 * 基于用户的协同过滤算法
 * 核心思想：给用户推荐与其兴趣相似的用户喜欢的电影
 */
@Slf4j
@Component
public class UserBasedCF {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieService movieService;

    /**
     * 余弦相似度计算
     * @param ratingsA 用户A的评分列表
     * @param ratingsB 用户B的评分列表
     * @return 相似度（0-1之间）
     */
    public double cosineSimilarity(Map<Integer, Double> ratingsA, Map<Integer, Double> ratingsB) {
        // 找到共同评分的电影
        Set<Integer> commonMovies = new HashSet<>(ratingsA.keySet());
        commonMovies.retainAll(ratingsB.keySet());

        if (commonMovies.isEmpty()) {
            return 0.0;
        }

        // 计算点积
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (Integer movieId : commonMovies) {
            double ratingA = ratingsA.get(movieId);
            double ratingB = ratingsB.get(movieId);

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
     * 计算用户相似度矩阵
     * @return 用户相似度矩阵 (userId -> (userId -> similarity))
     */
    public Map<Integer, Map<Integer, Double>> computeSimilarityMatrix() {
        log.info("开始计算用户相似度矩阵...");

        // 获取所有用户
        List<Integer> userIds = ratingService.getAllUserIds();
        if (userIds.isEmpty()) {
            log.warn("没有用户数据");
            return new HashMap<>();
        }

        // 获取所有评分，按用户分组
        Map<Integer, List<Rating>> ratingsByUser = new HashMap<>();
        List<Rating> allRatings = ratingService.findAll();
        for (Rating rating : allRatings) {
            ratingsByUser.computeIfAbsent(rating.getUserId(), k -> new ArrayList<>()).add(rating);
        }

        // 转换为 (userId -> (movieId -> rating)) 格式
        Map<Integer, Map<Integer, Double>> userRatings = new HashMap<>();
        for (Map.Entry<Integer, List<Rating>> entry : ratingsByUser.entrySet()) {
            Map<Integer, Double> movieRatings = new HashMap<>();
            for (Rating rating : entry.getValue()) {
                movieRatings.put(rating.getMovieId(), rating.getRating().doubleValue());
            }
            userRatings.put(entry.getKey(), movieRatings);
        }

        // 计算相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = new HashMap<>();
        int totalPairs = userIds.size() * (userIds.size() - 1) / 2;
        int currentPair = 0;

        for (int i = 0; i < userIds.size(); i++) {
            int userIdA = userIds.get(i);
            similarityMatrix.put(userIdA, new HashMap<>());

            for (int j = i + 1; j < userIds.size(); j++) {
                int userIdB = userIds.get(j);

                // 计算相似度
                double similarity = cosineSimilarity(
                    userRatings.getOrDefault(userIdA, new HashMap<>()),
                    userRatings.getOrDefault(userIdB, new HashMap<>())
                );

                // 双向存储相似度
                similarityMatrix.get(userIdA).put(userIdB, similarity);
                similarityMatrix.computeIfAbsent(userIdB, k -> new HashMap<>()).put(userIdA, similarity);

                currentPair++;
                if (currentPair % 100 == 0) {
                    log.debug("已计算 {}/{} 用户对", currentPair, totalPairs);
                }
            }
        }

        log.info("用户相似度矩阵计算完成，共计算 {} 个用户", userIds.size());
        return similarityMatrix;
    }

    /**
     * 为用户推荐电影
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @param k 选择最相似的k个用户
     * @return 推荐的电影列表 (movieId -> predictedRating)
     */
    public List<Map.Entry<Integer, Double>> recommend(Integer userId, int topN, int k) {
        log.info("为用户 {} 推荐电影，选择最相似的 {} 个用户", userId, k);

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

        // 计算用户相似度矩阵
        Map<Integer, Map<Integer, Double>> similarityMatrix = computeSimilarityMatrix();

        // 找到与目标用户最相似的k个用户
        Map<Integer, Double> similarUsers = similarityMatrix.getOrDefault(userId, new HashMap<>());
        List<Map.Entry<Integer, Double>> topKUsers = similarUsers.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(k)
            .collect(Collectors.toList());

        // 计算未评分电影的预测评分
        Map<Integer, Double> predictedRatings = new HashMap<>();

        for (Map.Entry<Integer, Double> userEntry : topKUsers) {
            Integer similarUserId = userEntry.getKey();
            double similarity = userEntry.getValue();

            // 获取相似用户的评分
            List<Rating> similarUserRatings = ratingService.findByUserId(similarUserId);

            for (Rating rating : similarUserRatings) {
                Integer movieId = rating.getMovieId();

                // 跳过用户已经评分的电影
                if (ratedMovieIds.contains(movieId)) {
                    continue;
                }

                // 累加预测评分（加权平均）
                predictedRatings.merge(movieId, rating.getRating().doubleValue() * similarity, Double::sum);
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
     * 获取与指定用户相似的用户
     * @param userId 用户ID
     * @param topN 返回前N个相似用户
     * @return 相似的用户列表 (userId -> similarity)
     */
    public List<Map.Entry<Integer, Double>> getSimilarUsers(Integer userId, int topN) {
        log.info("查找与用户 {} 相似的用户", userId);

        Map<Integer, Map<Integer, Double>> similarityMatrix = computeSimilarityMatrix();
        Map<Integer, Double> similarUsers = similarityMatrix.getOrDefault(userId, new HashMap<>());

        return similarUsers.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(topN)
            .collect(Collectors.toList());
    }
}