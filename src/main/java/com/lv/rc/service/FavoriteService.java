package com.lv.rc.service;

import com.lv.rc.entity.Favorite;
import com.lv.rc.entity.Movie;

import java.util.List;

public interface FavoriteService {

    /** 添加收藏 */
    Favorite add(Integer userId, Integer movieId);

    /** 取消收藏 */
    boolean remove(Integer userId, Integer movieId);

    /** 当前用户是否已收藏该电影 */
    boolean isFavorited(Integer userId, Integer movieId);

    /** 按ID查询收藏 */
    Favorite findById(Integer id);

    /** 查询全部收藏 */
    List<Favorite> findAll();

    /** 更新收藏 */
    Favorite update(Favorite favorite);

    /** 按ID删除收藏 */
    boolean deleteById(Integer id);

    /** 用户收藏的电影ID列表 */
    List<Integer> findMovieIdsByUserId(Integer userId);

    /** 用户收藏的电影列表（含详情） */
    List<Movie> findMoviesByUserId(Integer userId);
}
