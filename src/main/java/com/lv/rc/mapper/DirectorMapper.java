package com.lv.rc.mapper;

import com.lv.rc.entity.Director;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 导演Mapper接口
 */
@Mapper
public interface DirectorMapper {

    /**
     * 根据ID查询导演
     */
    Director findById(@Param("id") Integer id);

    /**
     * 根据姓名查询导演
     */
    Director findByName(@Param("name") String name);

    /**
     * 插入导演
     */
    int insert(Director director);

    /**
     * 更新导演
     */
    int update(Director director);

    /**
     * 删除导演
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询所有导演
     */
    List<Director> findAll();

    /**
     * 查询电影的导演
     */
    List<Director> findByMovieId(@Param("movieId") Integer movieId);

    /**
     * 批量查询多部电影的导演
     */
    List<Director> findByMovieIds(@Param("movieIds") List<Integer> movieIds);

    /**
     * 批量插入电影导演关联
     */
    int batchInsertMovieDirector(@Param("movieId") Integer movieId, @Param("directorIds") List<Integer> directorIds);

    /**
     * 删除电影的导演关联
     */
    int deleteMovieDirectorByMovieId(@Param("movieId") Integer movieId);

    List<Director> findAdminPage(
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