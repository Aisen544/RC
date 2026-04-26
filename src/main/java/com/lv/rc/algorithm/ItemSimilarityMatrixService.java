package com.lv.rc.algorithm;

import com.lv.rc.entity.Rating;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 电影相似度矩阵计算与缓存（供 Item-based CF 使用）
 */
@Slf4j
@Service
public class ItemSimilarityMatrixService {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieService movieService;

    // 缓存计算结果，优化算法性能
    @Cacheable(
            cacheNames = "similarityMatrix",
            cacheManager = "similarityMatrixCacheManager",
            key = "'global'",
            unless = "#result == null || #result.isEmpty()"
    )
    //movieId -> movieId -> similarity
    public Map<Integer, Map<Integer, Double>> computeSimilarityMatrix() {
        log.info("开始计算电影相似度矩阵...");

        List<Integer> movieIds = movieService.getAllMovieIds();
        if (movieIds.isEmpty()) {
            log.warn("没有电影数据");
            return new HashMap<>();
        }

        Map<Integer, List<Rating>> ratingsByMovie = new HashMap<>();
        List<Rating> allRatings = ratingService.findAll();
        //分组
        for (Rating rating : allRatings) {
            ratingsByMovie.computeIfAbsent(rating.getMovieId(), k -> new ArrayList<>()).add(rating);
        }
        //用户评分矩阵，movieId, userId -> rating
        Map<Integer, Map<Integer, Double>> movieRatings = new HashMap<>();
        for (Map.Entry<Integer, List<Rating>> entry : ratingsByMovie.entrySet()) {
            Map<Integer, Double> userRatings = new HashMap<>();
            for (Rating rating : entry.getValue()) {
                userRatings.put(rating.getUserId(), rating.getRating().doubleValue());
            }
            movieRatings.put(entry.getKey(), userRatings);
        }

        Map<Integer, Map<Integer, Double>> similarityMatrix = new HashMap<>();
        int totalPairs = movieIds.size() * (movieIds.size() - 1) / 2;
        int currentPair = 0;

        for (int i = 0; i < movieIds.size(); i++) {
            int movieIdA = movieIds.get(i);
            similarityMatrix.put(movieIdA, new HashMap<>());
            //上三角矩阵
            for (int j = i + 1; j < movieIds.size(); j++) {
                int movieIdB = movieIds.get(j);
                //计算余弦相似度
                double similarity = cosineSimilarity(
                        movieRatings.getOrDefault(movieIdA, new HashMap<>()),
                        movieRatings.getOrDefault(movieIdB, new HashMap<>())
                );
                //双向存储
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

    //余弦相似度计算
    private static double cosineSimilarity(Map<Integer, Double> ratingsA, Map<Integer, Double> ratingsB) {
        Set<Integer> commonUsers = new HashSet<>(ratingsA.keySet());
        commonUsers.retainAll(ratingsB.keySet());

        if (commonUsers.isEmpty()) {
            return 0.0;
        }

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
}
