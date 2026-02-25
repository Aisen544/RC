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

    @Value("${rc.recommendation.item-cf.weight:0.35}")
    private double itemCFWeight;

    @Value("${rc.recommendation.knowledge-graph.weight:0.35}")
    private double kgWeight;

    @Value("${rc.recommendation.new-movie.weight:0.3}")
    private double newMovieWeight;

    @Override
    public List<Movie> recommendForUser(Integer userId, int topN) {
        log.info("为用户 {} 进行混合推荐（ItemCF {:.0%} + KG {:.0%} + 新片 {:.0%}）",
            userId, itemCFWeight, kgWeight, newMovieWeight);

        // 获取 Item-based CF 推荐结果
        List<Movie> itemCFRecommendations = recommendByItemCF(userId, topN);

        // 获取知识图谱推荐结果
        List<Movie> kgRecommendations = recommendByKnowledgeGraph(userId, topN);

        // 获取新片推荐结果
        List<Movie> newMovieRecommendations = recommendByNewMovie(userId, topN);

        // 混合推荐：合并三种算法的结果
        Map<Integer, Movie> recommendationMap = new HashMap<>();

        // Item-based CF 权重（默认 35%）
        for (int i = 0; i < itemCFRecommendations.size(); i++) {
            Movie movie = itemCFRecommendations.get(i);
            movie.setPriority(movie.getPriority() + (itemCFRecommendations.size() - i) * itemCFWeight);
            recommendationMap.put(movie.getId(), movie);
        }

        // 知识图谱权重（默认 35%）
        for (int i = 0; i < kgRecommendations.size(); i++) {
            Movie movie = kgRecommendations.get(i);
            if (recommendationMap.containsKey(movie.getId())) {
                // 已存在，累加权重
                recommendationMap.get(movie.getId()).setPriority(
                    recommendationMap.get(movie.getId()).getPriority() + (kgRecommendations.size() - i) * kgWeight
                );
            } else {
                // 不存在，添加到推荐
                movie.setPriority((kgRecommendations.size() - i) * kgWeight);
                recommendationMap.put(movie.getId(), movie);
            }
        }

        // 新片推荐权重（默认 30%）
        for (int i = 0; i < newMovieRecommendations.size(); i++) {
            Movie movie = newMovieRecommendations.get(i);
            if (recommendationMap.containsKey(movie.getId())) {
                // 已存在，累加权重
                recommendationMap.get(movie.getId()).setPriority(
                    recommendationMap.get(movie.getId()).getPriority() + (newMovieRecommendations.size() - i) * newMovieWeight
                );
            } else {
                // 不存在，添加到推荐
                movie.setPriority((newMovieRecommendations.size() - i) * newMovieWeight);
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

        // 注意：User-based CF 已从混合推荐中移除，但保留接口用于兼容
        // 使用 Item-based CF 代替
        return recommendByItemCF(userId, topN);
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

    @Override
    public List<Movie> recommendByNewMovie(Integer userId, int topN) {
        log.info("为用户 {} 进行新片推荐", userId);

        // 获取推荐的电影ID列表
        List<Map.Entry<Integer, Double>> recommendations = newMovieRecommendation.recommend(userId, topN);

        // 转换为电影对象
        List<Movie> movies = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : recommendations) {
            Movie movie = movieService.findById(entry.getKey());
            if (movie != null) {
                movie.setPriority(entry.getValue());
                movies.add(movie);
            }
        }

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

        // 转换为电影对象
        List<Movie> movies = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : recommendations) {
            Movie movie = movieService.findById(entry.getKey());
            if (movie != null) {
                movie.setPriority(entry.getValue());
                movies.add(movie);
            }
        }

        log.info("知识图谱推荐完成，为用户 {} 推荐了 {} 部电影", userId, movies.size());
        return movies;
    }
}