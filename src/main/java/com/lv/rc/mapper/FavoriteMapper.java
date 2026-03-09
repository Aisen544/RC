package com.lv.rc.mapper;

import com.lv.rc.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    int insert(Favorite favorite);

    int deleteByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    Favorite findByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    List<Favorite> findByUserId(@Param("userId") Integer userId);

    List<Integer> findMovieIdsByUserId(@Param("userId") Integer userId);

    int countByMovieId(@Param("movieId") Integer movieId);
}
