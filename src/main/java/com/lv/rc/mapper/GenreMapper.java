package com.lv.rc.mapper;

import com.lv.rc.entity.Genre;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电影类型Mapper接口
 */
@Mapper
public interface GenreMapper {

    /**
     * 根据ID查询类型
     */
    Genre findById(@Param("id") Integer id);

    /**
     * 根据名称查询类型
     */
    Genre findByName(@Param("name") String name);

    /**
     * 插入类型
     */
    int insert(Genre genre);

    /**
     * 更新类型
     */
    int update(Genre genre);

    /**
     * 删除类型
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询所有类型
     */
    List<Genre> findAll();

    /**
     * 查询电影的类型
     */
    List<Genre> findByMovieId(@Param("movieId") Integer movieId);

    /**
     * 批量查询多部电影的类型
     */
    List<Genre> findByMovieIds(@Param("movieIds") List<Integer> movieIds);

    /**
     * 批量插入电影类型关联
     */
    int batchInsertMovieGenre(@Param("movieId") Integer movieId, @Param("genreIds") List<Integer> genreIds);

    /**
     * 删除电影的类型关联
     */
    int deleteMovieGenreByMovieId(@Param("movieId") Integer movieId);

    List<Genre> findAdminPage(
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