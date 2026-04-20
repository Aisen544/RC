package com.lv.rc.service.impl;

import com.lv.rc.entity.Comment;
import com.lv.rc.mapper.CommentMapper;
import com.lv.rc.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional
    public Comment add(Integer userId, Integer movieId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        Comment c = new Comment();
        c.setUserId(userId);
        c.setMovieId(movieId);
        c.setContent(content.trim());
        commentMapper.insert(c);
        return commentMapper.findById(c.getId());
    }

    @Override
    @Transactional
    public boolean delete(Long commentId, Integer userId) {
        return commentMapper.deleteByIdAndUserId(commentId, userId) > 0;
    }

    @Override
    public Comment findById(Long commentId) {
        return commentMapper.findById(commentId);
    }

    @Override
    @Transactional
    public boolean adminDelete(Long commentId, Integer adminUserId) {
        return commentMapper.softDeleteByIdForAdmin(commentId, adminUserId) > 0;
    }

    @Override
    public List<Comment> findByMovieId(Integer movieId) {
        List<Comment> list = commentMapper.findByMovieId(movieId);
        return list != null ? list : List.of();
    }

    @Override
    public int countByMovieId(Integer movieId) {
        return commentMapper.countByMovieId(movieId);
    }

    @Override
    public int count() {
        return commentMapper.count();
    }

    @Override
    public int countNewCommentsSince(LocalDateTime since) {
        return commentMapper.countNewCommentsSince(since);
    }
}
