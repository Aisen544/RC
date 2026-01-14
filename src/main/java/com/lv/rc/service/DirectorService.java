package com.lv.rc.service;

import com.lv.rc.entity.Director;

import java.util.List;

/**
 * 导演服务接口
 */
public interface DirectorService {

    /**
     * 根据ID查询导演
     */
    Director findById(Integer id);

    /**
     * 根据姓名查询导演
     */
    Director findByName(String name);

    /**
     * 创建导演
     */
    Director create(Director director);

    /**
     * 更新导演
     */
    Director update(Director director);

    /**
     * 删除导演
     */
    boolean deleteById(Integer id);

    /**
     * 查询所有导演
     */
    List<Director> findAll();

    /**
     * 查询电影的导演
     */
    List<Director> findByMovieId(Integer movieId);
}