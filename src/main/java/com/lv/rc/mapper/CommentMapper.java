package com.lv.rc.mapper;

import com.lv.rc.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment comment);

    int deleteById(@Param("id") Long id);

    Comment findById(@Param("id") Long id);

    List<Comment> findByMovieId(@Param("movieId") Integer movieId);

    int countByMovieId(@Param("movieId") Integer movieId);

    /** 删除某用户某条评论（校验归属用） */
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Integer userId);

    /** 管理员删除评论（软删，不校验归属） */
    int softDeleteByIdForAdmin(@Param("id") Long id, @Param("adminId") Integer adminId);
}
