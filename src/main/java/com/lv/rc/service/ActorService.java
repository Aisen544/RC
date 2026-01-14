package com.lv.rc.service;

import com.lv.rc.entity.Actor;

import java.util.List;

/**
 * 演员服务接口
 */
public interface ActorService {

    /**
     * 根据ID查询演员
     */
    Actor findById(Integer id);

    /**
     * 根据姓名查询演员
     */
    Actor findByName(String name);

    /**
     * 创建演员
     */
    Actor create(Actor actor);

    /**
     * 更新演员
     */
    Actor update(Actor actor);

    /**
     * 删除演员
     */
    boolean deleteById(Integer id);

    /**
     * 查询所有演员
     */
    List<Actor> findAll();

    /**
     * 查询电影的演员
     */
    List<Actor> findByMovieId(Integer movieId);
}