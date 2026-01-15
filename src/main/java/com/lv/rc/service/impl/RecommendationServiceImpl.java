package com.lv.rc.service.impl;

import com.lv.rc.algorithm.ItemBasedCF;
import com.lv.rc.algorithm.UserBasedCF;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 */
@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private ItemBasedCF itemBasedCF;

    @Autowired
    private UserBasedCF userBasedCF;

    @Autowired
    private MovieService movieService;

    @Override
    public List<Movie> recommendForUser(Integer userId, int topN) {
        log.info("为用户 {} 进行混合推荐", userId);

        // 获取 Item-based CF 推荐结果
        List<Movie> itemCFRecommendations = recommendByItemCF(userId, topN);

        // 获取 User-based CF 推荐结果
        List<Movie> userCFRecommendations = recommendByUserCF(userId, topN, 10);

        // 混合推荐：合并两种算法的结果
        Map<Integer, Movie> recommendationMap = new HashMap<>();

        // Item-based CF 权重 0.6
        for (int i = 0; i < itemCFRecommendations.size(); i++) {
            Movie movie = itemCFRecommendations.get(i);
            movie.setPriority(movie.getPriority() + (itemCFRecommendations.size() - i) * 0.6);
            recommendationMap.put(movie.getId(), movie);
        }

        // User-based CF 权重 0.4
        for (int i = 0; i < userCFRecommendations.size(); i++) {
            Movie movie = userCFRecommendations.get(i);
            if (recommendationMap.containsKey(movie.getId())) {
                // 已存在，累加权重
                recommendationMap.get(movie.getId()).setPriority(
                    recommendationMap.get(movie.getId()).getPriority() + (userCFRecommendations.size() - i) * 0.4
                );
            } else {
                // 不存在，添加到推荐
                movie.setPriority((userCFRecommendations.size() - i) * 0.4);
                recommendationMap.put(movie.getId(), movie);
            }
        }

        // 按权重排序
        List<Movie> recommendations = recommendationMap.values().stream()
            .sorted((a, b) -> Double.compare(b.getPriority(), a.getPriority()))
            .limit(topN)
            .collect(Collectors.toList());

        log.info("混合推荐完成，为用户 {} 推荐了 {} 部电影", userId, recommendations.size());
        return recommendations;
    }

    @Override
    public List<Movie> recommendByItemCF(Integer userId, int topN) {
        log.info("为用户 {} 进行 Item-based CF 推荐", userId);

        // 获取推荐的电影ID列表
        List<Map.Entry<Integer, Double>> recommendations = itemBasedCF.recommend(userId, topN);

        // 转换为电影对象
        List<Movie> movies = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : recommendations) {
            Movie movie = movieService.findById(entry.getKey());
            if (movie != null) {
                movie.setPriority(entry.getValue());
                movies.add(movie);
            }
        }

        log.info("Item-based CF 推荐完成，为用户 {} 推荐了 {} 部电影", userId, movies.size());
        return movies;
    }

    @Override
    public List<Movie> recommendByUserCF(Integer userId, int topN, int k) {
        log.info("为用户 {} 进行 User-based CF 推荐，选择最相似的 {} 个用户", userId, k);

        // 获取推荐的电影ID列表
        List<Map.Entry<Integer, Double>> recommendations = userBasedCF.recommend(userId, topN, k);

        // 转换为电影对象
        List<Movie> movies = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : recommendations) {
            Movie movie = movieService.findById(entry.getKey());
            if (movie != null) {
                movie.setPriority(entry.getValue());
                movies.add(movie);
            }
        }

        log.info("User-based CF 推荐完成，为用户 {} 推荐了 {} 部电影", userId, movies.size());
        return movies;
    }

    @Override
    public List<Movie> getSimilarMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相似的电影", movieId);

        // 获取相似的电影ID列表
        List<Map.Entry<Integer, Double>> similarMovies = itemBasedCF.getSimilarMovies(movieId, topN);

        // 转换为电影对象
        List<Movie> movies = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : similarMovies) {
            Movie movie = movieService.findById(entry.getKey());
            if (movie != null) {
                movie.setPriority(entry.getValue());
                movies.add(movie);
            }
        }

        log.info("找到 {} 部与电影 {} 相似电影", movies.size(), movieId);
        return movies;
    }
}