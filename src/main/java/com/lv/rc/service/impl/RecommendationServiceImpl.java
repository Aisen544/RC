package com.lv.rc.service.impl;

import com.lv.rc.algorithm.ItemBasedCF;
import com.lv.rc.algorithm.KnowledgeGraphRecommendation;
import com.lv.rc.algorithm.NewMovieRecommendation;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 * 混合推荐策略：Item-based CF 35% + 知识图谱 35% + 新片推荐 30%
 */
@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private ItemBasedCF itemBasedCF;

    @Autowired
    private KnowledgeGraphRecommendation knowledgeGraphRecommendation;

    @Autowired
    private NewMovieRecommendation newMovieRecommendation;

    @Autowired
    private MovieService movieService;

    //权重配置
    @Value("${rc.recommendation.item-cf.weight:0.35}")
    private double itemCFWeight;

    @Value("${rc.recommendation.knowledge-graph.weight:0.35}")
    private double kgWeight;

    @Value("${rc.recommendation.new-movie.weight:0.3}")
    private double newMovieWeight;

    @Override
    @Cacheable(value = "recommendations", key = "'user:' + #userId + ':' + #topN", unless = "#result == null || #result.isEmpty()")
    public List<Movie> recommendForUser(Integer userId, int topN) {
        log.info("为用户 {} 进行混合推荐（ItemCF {:.0%} + KG {:.0%} + 新片 {:.0%}）",
            userId, itemCFWeight, kgWeight, newMovieWeight);

        // 获取所有推荐的电影ID和权重
        Map<Integer, Double> movieWeightMap = new HashMap<>();

        // 获取 Item-based CF 推荐的电影ID列表
        List<Map.Entry<Integer, Double>> itemCFRecommendations = itemBasedCF.recommend(userId, topN);
        for (int i = 0; i < itemCFRecommendations.size(); i++) {
            Double weight = itemCFRecommendations.get(i).getValue();
            Double enhancedWeight = weight + (itemCFRecommendations.size() - i) * itemCFWeight;
            movieWeightMap.merge(itemCFRecommendations.get(i).getKey(), enhancedWeight, Double::sum);
        }

        // 获取知识图谱推荐的电影ID列表
        List<Map.Entry<Integer, Double>> kgRecommendations = knowledgeGraphRecommendation.recommend(userId, topN);
        for (int i = 0; i < kgRecommendations.size(); i++) {
            Double weight = kgRecommendations.get(i).getValue();
            Double enhancedWeight = weight + (kgRecommendations.size() - i) * kgWeight;
            movieWeightMap.merge(kgRecommendations.get(i).getKey(), enhancedWeight, Double::sum);
        }
        //enhancedWeight = 原始预测评分 + (排名位置倒数) × 算法权重  ——排名奖励

        // 获取新片推荐的电影ID列表
        List<Map.Entry<Integer, Double>> newMovieRecommendations = newMovieRecommendation.recommend(userId, topN);
        for (int i = 0; i < newMovieRecommendations.size(); i++) {
            Double weight = newMovieRecommendations.get(i).getValue();
            Double enhancedWeight = weight + (newMovieRecommendations.size() - i) * newMovieWeight;
            movieWeightMap.merge(newMovieRecommendations.get(i).getKey(), enhancedWeight, Double::sum);
        }

        if (movieWeightMap.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询所有推荐电影
        List<Integer> movieIds = new ArrayList<>(movieWeightMap.keySet());
        List<Movie> movies = movieService.findByIds(movieIds);

        // 临时存储权重用于排序
        for (Movie movie : movies) {
            movie.setPriority(movieWeightMap.getOrDefault(movie.getId(), 0.0));
        }

        movies.sort((a, b) -> Double.compare(b.getPriority(), a.getPriority()));

        List<Movie> recommendations = movies.stream()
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

        if (recommendations.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询电影信息
        List<Integer> movieIds = recommendations.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Movie> movies = movieService.findByIds(movieIds);

        // 设置推荐权重
        Map<Integer, Double> weightMap = recommendations.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Movie movie : movies) {
            movie.setPriority(weightMap.getOrDefault(movie.getId(), 0.0));
        }

        // 按权重排序
        movies.sort((a, b) -> Double.compare(b.getPriority(), a.getPriority()));

        log.info("Item-based CF 推荐完成，为用户 {} 推荐了 {} 部电影", userId, movies.size());
        return movies;
    }

    @Override
    public List<Movie> recommendByUserCF(Integer userId, int topN, int k) {
        log.info("为用户 {} 进行 User-based CF 推荐，选择最相似的 {} 个用户", userId, k);

        // 注意：User-based CF 已从混合推荐中移除，但保留接口用于兼容
        // 使用 Item-based CF 代替
        return recommendByItemCF(userId, topN);
    }

    @Override
    public List<Movie> getSimilarMovies(Integer movieId, int topN) {
        log.info("查找与电影 {} 相似的电影", movieId);

        // 获取相似的电影ID列表
        List<Map.Entry<Integer, Double>> similarMovies = itemBasedCF.getSimilarMovies(movieId, topN);

        if (similarMovies.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询电影信息
        List<Integer> movieIds = similarMovies.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Movie> movies = movieService.findByIds(movieIds);

        // 设置相似度权重
        Map<Integer, Double> weightMap = similarMovies.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Movie movie : movies) {
            movie.setPriority(weightMap.getOrDefault(movie.getId(), 0.0));
        }

        // 按权重排序
        movies.sort((a, b) -> Double.compare(b.getPriority(), a.getPriority()));

        log.info("找到 {} 部与电影 {} 相似电影", movies.size(), movieId);
        return movies;
    }

    @Override
    public List<Movie> recommendByNewMovie(Integer userId, int topN) {
        log.info("为用户 {} 进行新片推荐", userId);

        // 获取推荐的电影ID列表
        List<Map.Entry<Integer, Double>> recommendations = newMovieRecommendation.recommend(userId, topN);

        if (recommendations.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询电影信息
        List<Integer> movieIds = recommendations.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Movie> movies = movieService.findByIds(movieIds);

        // 设置推荐权重
        Map<Integer, Double> weightMap = recommendations.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Movie movie : movies) {
            movie.setPriority(weightMap.getOrDefault(movie.getId(), 0.0));
        }

        // 按权重排序
        movies.sort((a, b) -> Double.compare(b.getPriority(), a.getPriority()));

        log.info("新片推荐完成，为用户 {} 推荐了 {} 部新片", userId, movies.size());
        return movies;
    }

    /**
     * 基于知识图谱的推荐（内部方法）
     */
    private List<Movie> recommendByKnowledgeGraph(Integer userId, int topN) {
        log.info("为用户 {} 进行知识图谱推荐", userId);

        // 获取推荐的电影ID列表
        List<Map.Entry<Integer, Double>> recommendations = knowledgeGraphRecommendation.recommend(userId, topN);

        if (recommendations.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询电影信息
        List<Integer> movieIds = recommendations.stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Movie> movies = movieService.findByIds(movieIds);

        // 设置推荐权重
        Map<Integer, Double> weightMap = recommendations.stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Movie movie : movies) {
            movie.setPriority(weightMap.getOrDefault(movie.getId(), 0.0));
        }

        // 按权重排序
        movies.sort((a, b) -> Double.compare(b.getPriority(), a.getPriority()));

        log.info("知识图谱推荐完成，为用户 {} 推荐了 {} 部电影", userId, movies.size());
        return movies;
    }
}