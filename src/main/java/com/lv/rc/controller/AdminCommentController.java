package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Comment;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.AdminAuditLogService;
import com.lv.rc.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员评论管理接口（软删）。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private AdminAuditLogService adminAuditLogService;

    @DeleteMapping("/comments/{id}")
    public Result<Boolean> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            Comment comment = commentService.findById(id);
            if (comment == null) {
                return Result.error("评论不存在或已删除");
            }

            boolean ok = commentService.adminDelete(id, adminUserId);
            if (ok) {
                Map<String, Object> meta = new HashMap<>();
                meta.put("movieId", comment.getMovieId());
                meta.put("commentUserId", comment.getUserId());
                meta.put("deletedBy", adminUserId);

                adminAuditLogService.log(
                        adminUserId,
                        "DELETE_COMMENT",
                        "COMMENT",
                        id,
                        meta,
                        request.getRemoteAddr()
                );
            }

            return Result.success(ok, ok ? "已删除" : "删除失败或无权限");
        } catch (Exception e) {
            log.error("管理员删除评论失败", e);
            return Result.error("管理员删除评论失败");
        }
    }
}

