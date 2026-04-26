package com.lv.rc.mapper;

import com.lv.rc.entity.Actor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 演员Mapper接口
 */
@Mapper
public interface ActorMapper {

    /**
     * 根据ID查询演员
     */
    Actor findById(@Param("id") Integer id);

    /**
     * 根据姓名查询演员
     */
    Actor findByName(@Param("name") String name);

    /**
     * 插入演员
     */
    int insert(Actor actor);

    /**
     * 更新演员
     */
    int update(Actor actor);

    /**
     * 删除演员
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询所有演员
     */
    List<Actor> findAll();

    /**
     * 查询电影的演员
     */
    List<Actor> findByMovieId(@Param("movieId") Integer movieId);

    /**
     * 批量查询多部电影的演员
     */
    List<Actor> findByMovieIds(@Param("movieIds") List<Integer> movieIds);

    /**
     * 批量插入电影演员关联
     */
    int batchInsertMovieActor(@Param("movieId") Integer movieId, @Param("actorIds") List<Integer> actorIds);

    /**
     * 删除电影的演员关联
     */
    int deleteMovieActorByMovieId(@Param("movieId") Integer movieId);

    List<Actor> findAdminPage(
            @Param("offset") Integer offset,
            @Param("size") Integer size,
            @Param("keyword") String keyword,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("includeDeleted") Boolean includeDeleted
    );

    int countAdminPage(
            @Param("keyword") String keyword,
            @Param("includeDeleted") Boolean includeDeleted
    );
}