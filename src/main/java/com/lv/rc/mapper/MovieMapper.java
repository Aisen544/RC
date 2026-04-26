package com.lv.rc.mapper;

import com.lv.rc.entity.Movie;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

/**
 * 电影Mapper接口
 */
@Mapper
public interface MovieMapper {

    /**
     * 根据ID查询电影
     */
    Movie findById(@Param("id") Integer id);

    /**
     * 根据ID列表批量查询电影
     */
    List<Movie> findByIds(@Param("ids") List<Integer> ids);

    /**
     * 根据标题模糊查询电影
     */
    List<Movie> findByTitleLike(@Param("title") String title);

    /**
     * 根据标题和上映日期查询电影（导入幂等键）
     */
    Movie findByTitleAndReleaseDate(@Param("title") String title, @Param("releaseDate") LocalDate releaseDate);

    /**
     * 插入电影
     */
    int insert(Movie movie);

    /**
     * 更新电影
     */
    int update(Movie movie);

    /**
     * 删除电影
     */
    int deleteById(@Param("id") Integer id);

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
    List<Movie> findByPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计电影总数
     */
    int count();

    /**
     * 根据数据来源查询电影
     */
    List<Movie> findBySource(@Param("source") String source);

    /**
     * 查询指定时间后爬取的电影
     */
    List<Movie> findMoviesCrawledSince(@Param("since") LocalDateTime since);

    /**
     * 查询评分最高的新电影
     */
    List<Movie> findPopularNewMovies(@Param("limit") int limit);

    /**
     * 查询热门电影（使用 SQL 直接排序）
     */
    List<Movie> findPopularMovies(@Param("limit") int limit);

    /**
     * 分页查询热门电影（使用 SQL 直接排序）
     */
    List<Movie> findPopularMoviesPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计热门电影数量
     */
    int countPopularMovies();

    /**
     * 查询最新电影（使用 SQL 直接排序）
     */
    List<Movie> findLatestMovies(@Param("limit") int limit);

    /**
     * 分页查询最新电影（使用 SQL 直接排序）
     */
    List<Movie> findLatestMoviesPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 统计最新电影数量
     */
    int countLatestMovies();

    /**
     * 更新电影评分
     */
    int updateRating(@Param("id") Integer id, @Param("rating") Double rating, @Param("count") Integer count);

    /**
     * 查询没有海报的电影
     */
    List<Movie> findMoviesWithoutPoster();

    /**
     * 更新电影海报地址
     */
    int updatePosterUrl(@Param("id") Integer id, @Param("posterUrl") String posterUrl);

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
     * 统计指定时间后新增的电影数量（按 movie.created_at）
     */
    int countNewMoviesSince(@Param("since") LocalDateTime since);

    /**
     * 统计区间内新增的电影数量（按 movie.created_at）
     */
    int countNewMoviesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 管理端分页列表
     */
    List<Movie> findAdminPage(
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("keyword") String keyword,
            @Param("source") String source,
            @Param("releaseDateStart") LocalDate releaseDateStart,
            @Param("releaseDateEnd") LocalDate releaseDateEnd,
            @Param("ratingMin") Double ratingMin,
            @Param("ratingMax") Double ratingMax,
            @Param("runtimeMin") Integer runtimeMin,
            @Param("runtimeMax") Integer runtimeMax,
            @Param("hasPoster") Boolean hasPoster,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder
    );

    int countAdminPage(
            @Param("keyword") String keyword,
            @Param("source") String source,
            @Param("releaseDateStart") LocalDate releaseDateStart,
            @Param("releaseDateEnd") LocalDate releaseDateEnd,
            @Param("ratingMin") Double ratingMin,
            @Param("ratingMax") Double ratingMax,
            @Param("runtimeMin") Integer runtimeMin,
            @Param("runtimeMax") Integer runtimeMax,
            @Param("hasPoster") Boolean hasPoster
    );
}