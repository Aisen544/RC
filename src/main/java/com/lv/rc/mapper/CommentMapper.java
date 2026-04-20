package com.lv.rc.mapper;

import com.lv.rc.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment comment);

    int deleteById(@Param("id") Long id);

    Comment findById(@Param("id") Long id);

    List<Comment> findByMovieId(@Param("movieId") Integer movieId);

    int countByMovieId(@Param("movieId") Integer movieId);

    int count();

    int countNewCommentsSince(@Param("since") LocalDateTime since);

    /** 删除某用户某条评论（校验归属用） */
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Integer userId);

    /** 管理员删除评论（软删，不校验归属） */
    int softDeleteByIdForAdmin(@Param("id") Long id, @Param("adminId") Integer adminId);

    /** 管理端分页列表 */
    List<Comment> findAdminPage(
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("keyword") String keyword,
            @Param("movieId") Integer movieId,
            @Param("userId") Integer userId,
            @Param("createdStart") LocalDateTime createdStart,
            @Param("createdEnd") LocalDateTime createdEnd,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("includeDeleted") Boolean includeDeleted
    );

    int countAdminPage(
            @Param("keyword") String keyword,
            @Param("movieId") Integer movieId,
            @Param("userId") Integer userId,
            @Param("createdStart") LocalDateTime createdStart,
            @Param("createdEnd") LocalDateTime createdEnd,
            @Param("includeDeleted") Boolean includeDeleted
    );
}
