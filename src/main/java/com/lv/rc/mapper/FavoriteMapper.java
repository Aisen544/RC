package com.lv.rc.mapper;

import com.lv.rc.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    int insert(Favorite favorite);

    int update(Favorite favorite);

    int deleteById(@Param("id") Integer id);

    int deleteByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    Favorite findById(@Param("id") Integer id);

    Favorite findByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    Favorite findByUserAndMovieIncludeDeleted(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    int restoreByUserAndMovie(@Param("userId") Integer userId, @Param("movieId") Integer movieId);

    List<Favorite> findAll();

    List<Favorite> findByUserId(@Param("userId") Integer userId);

    List<Integer> findMovieIdsByUserId(@Param("userId") Integer userId);

    int countByMovieId(@Param("movieId") Integer movieId);

    List<Favorite> findAdminPage(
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
