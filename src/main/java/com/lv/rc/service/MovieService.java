package com.lv.rc.service;

import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电影服务接口
 */
public interface MovieService {

    /**
     * 根据ID查询电影
     */
    Movie findById(Integer id);

    /**
     * 根据ID列表批量查询电影
     */
    List<Movie> findByIds(List<Integer> movieIds);

    /**
     * 根据标题模糊查询电影
     */
    List<Movie> findByTitle(String title);

    /**
     * 创建电影
     */
    Movie create(Movie movie);

    /**
     * 更新电影
     */
    Movie update(Movie movie);

    /**
     * 删除电影
     */
    boolean deleteById(Integer id);

    /**
     * 查询所有电影
     */
    List<Movie> findAll();

    /**
     * 获取所有电影ID
     */
    List<Integer> getAllMovieIds();

    /**
     * 分页查询电影
     */
    List<Movie> findByPage(int offset, int limit);

    /**
     * 统计电影总数
     */
    int count();

    /**
     * 至少有一条导演关联的电影数量
     */
    int countMoviesWithDirectors();

    /**
     * 至少有一条演员关联的电影数量
     */
    int countMoviesWithActors();

    /**
     * 至少有一条类型关联的电影数量
     */
    int countMoviesWithGenres();

    /**
     * 根据数据来源查询电影
     */
    List<Movie> findBySource(String source);

    /**
     * 查询指定时间后爬取的电影
     */
    List<Movie> findMoviesCrawledSince(LocalDateTime since);

    /**
     * 统计指定时间后新增的电影数量（按 movie.created_at）
     */
    int countNewMoviesSince(LocalDateTime since);

    /**
     * 统计区间内新增的电影数量（按 movie.created_at）
     */
    int countNewMoviesBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 查询评分最高的新电影
     */
    List<Movie> findPopularNewMovies(int limit);

    /**
     * 查询热门电影（按评分排序）
     */
    List<Movie> findPopularMovies(int limit);

    /**
     * 分页查询热门电影（按评分排序）
     */
    List<Movie> findPopularMoviesPage(int offset, int limit);

    /**
     * 统计热门电影数量
     */
    int countPopularMovies();

    /**
     * 查询最新电影（按上映日期排序）
     */
    List<Movie> findLatestMovies(int limit);

    /**
     * 分页查询最新电影（按上映日期排序）
     */
    List<Movie> findLatestMoviesPage(int offset, int limit);

    /**
     * 统计最新电影数量
     */
    int countLatestMovies();

    /**
     * 查询电影的类型
     */
    List<Genre> findGenresByMovieId(Integer movieId);

    /**
     * 更新电影评分
     */
    void updateRating(Integer movieId, Double rating, Integer count);

    /**
     * 搜索电影（支持标题搜索）
     */
    List<Movie> search(String keyword);

    /**
     * 获取电影详情（包含类型）
     */
    Movie getMovieDetail(Integer id);
}