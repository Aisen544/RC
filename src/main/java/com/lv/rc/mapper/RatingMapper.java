package com.lv.rc.mapper;

import com.lv.rc.entity.Rating;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评分Mapper接口
 */
@Mapper
public interface RatingMapper {

    /**
     * 根据ID查询评分
     */
    Rating findById(@Param("id") Long id);

    /**
     * 查询用户对某部电影的评分
     */
    Rating findByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    /**
     * 插入评分
     */
    int insert(Rating rating);

    /**
     * 更新评分
     */
    int update(Rating rating);

    /**
     * 删除评分
     */
    int deleteById(@Param("id") Long id);

    /**
     * 查询某用户的所有评分
     */
    List<Rating> findByUserId(@Param("userId") Integer userId);

    /**
     * 查询某电影的所有评分
     */
    List<Rating> findByMovieId(@Param("movieId") Integer movieId);

    /**
     * 查询所有评分
     */
    List<Rating> findAll();

    /**
     * 获取所有用户ID
     */
    List<Integer> getAllUserIds();

    /**
     * 获取用户评分最高的N部电影
     */
    List<Rating> getTopRatingsByUser(@Param("userId") Integer userId, @Param("limit") int limit);

    /**
     * 统计用户评分数量
     */
    int countByUserId(@Param("userId") Integer userId);

    /**
     * 统计电影评分数量
     */
    int countByMovieId(@Param("movieId") Integer movieId);

    /**
     * 计算电影平均评分
     */
    Double getAverageRating(@Param("movieId") Integer movieId);

    /**
     * 批量插入评分
     */
    int batchInsert(@Param("ratings") List<Rating> ratings);

    List<Rating> findAdminPage(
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