package com.lv.rc.service;

import com.lv.rc.entity.Comment;

import java.util.List;

public interface CommentService {

    Comment add(Integer userId, Integer movieId, String content);

    boolean delete(Long commentId, Integer userId);

    List<Comment> findByMovieId(Integer movieId);

    int countByMovieId(Integer movieId);
}
