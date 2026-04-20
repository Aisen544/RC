package com.lv.rc.service;

import com.lv.rc.entity.Comment;

import java.time.LocalDateTime;
import java.util.List;

public interface CommentService {

    Comment add(Integer userId, Integer movieId, String content);

    boolean delete(Long commentId, Integer userId);

    Comment findById(Long commentId);

    boolean adminDelete(Long commentId, Integer adminUserId);

    List<Comment> findByMovieId(Integer movieId);

    int countByMovieId(Integer movieId);

    int count();

    int countNewCommentsSince(LocalDateTime since);
}
