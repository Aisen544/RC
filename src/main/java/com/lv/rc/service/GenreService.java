package com.lv.rc.service;

import com.lv.rc.entity.Genre;

import java.util.List;

/**
 * 电影类型服务接口
 */
public interface GenreService {

    /**
     * 根据ID查询类型
     */
    Genre findById(Integer id);

    /**
     * 根据名称查询类型
     */
    Genre findByName(String name);

    /**
     * 创建类型
     */
    Genre create(Genre genre);

    /**
     * 更新类型
     */
    Genre update(Genre genre);

    /**
     * 删除类型
     */
    boolean deleteById(Integer id);

    /**
     * 查询所有类型
     */
    List<Genre> findAll();

    /**
     * 查询电影的类型
     */
    List<Genre> findByMovieId(Integer movieId);
}