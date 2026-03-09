package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Comment;
import com.lv.rc.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 电影评论接口
 */
@Slf4j
@RestController
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 获取某电影的评论列表 GET /api/movies/{movieId}/comments
     */
    @GetMapping("/api/movies/{movieId}/comments")
    public Result<List<Comment>> list(@PathVariable Integer movieId) {
        List<Comment> list = commentService.findByMovieId(movieId);
        return Result.success(list);
    }

    /**
     * 发表评论 POST /api/movies/{movieId}/comments
     */
    @PostMapping("/api/movies/{movieId}/comments")
    public Result<Comment> add(
            @PathVariable Integer movieId,
            @RequestBody Map<String, Object> body) {
        Integer userId = toInt(body.get("userId"));
        String content = body.get("content") != null ? body.get("content").toString().trim() : "";
        if (userId == null) {
            return Result.error("userId 不能为空");
        }
        if (content.isEmpty()) {
            return Result.error("评论内容不能为空");
        }
        Comment c = commentService.add(userId, movieId, content);
        return Result.success(c, "评论成功");
    }

    /**
     * 删除评论 DELETE /api/comments/{id}?userId=1
     */
    @DeleteMapping("/api/comments/{id}")
    public Result<Boolean> delete(
            @PathVariable Long id,
            @RequestParam Integer userId) {
        boolean ok = commentService.delete(id, userId);
        return Result.success(ok, ok ? "已删除" : "删除失败或无权限");
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }
}
