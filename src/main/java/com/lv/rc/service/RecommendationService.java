package com.lv.rc.service;

import com.lv.rc.entity.Movie;

import java.util.List;

/**
 * 推荐服务接口
 */
public interface RecommendationService {

    /**
     * 为用户推荐电影（混合推荐）
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的电影列表
     */
    List<Movie> recommendForUser(Integer userId, int topN);

    /**
     * 基于物品的协同过滤推荐
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的电影列表
     */
    List<Movie> recommendByItemCF(Integer userId, int topN);

    /**
     * 基于用户的协同过滤推荐
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @param k 选择最相似的k个用户
     * @return 推荐的电影列表
     */
    List<Movie> recommendByUserCF(Integer userId, int topN, int k);

    /**
     * 获取与指定电影相似的电影
     * @param movieId 电影ID
     * @param topN 返回前N个相似电影
     * @return 相似的电影列表
     */
    List<Movie> getSimilarMovies(Integer movieId, int topN);

    /**
     * 基于用户偏好的新片推荐
     * @param userId 用户ID
     * @param topN 返回前N个推荐
     * @return 推荐的新片列表
     */
    List<Movie> recommendByNewMovie(Integer userId, int topN);
}