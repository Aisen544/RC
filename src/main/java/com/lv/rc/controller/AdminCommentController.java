package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Comment;
import com.lv.rc.mapper.CommentMapper;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.AdminAuditLogService;
import com.lv.rc.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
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
    private CommentMapper commentMapper;

    @Autowired
    private AdminAuditLogService adminAuditLogService;

    /**
     * 评论分页列表（管理端）
     */
    @GetMapping("/comments")
    public Result<Map<String, Object>> listComments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer movieId,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String createdStart,
            @RequestParam(required = false) String createdEnd,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            int safePage = page == null || page < 1 ? 1 : page;
            int safeSize = size == null || size < 1 ? 20 : size;
            int offset = (safePage - 1) * safeSize;
            LocalDateTime safeCreatedStart = parseDateStart(createdStart);
            LocalDateTime safeCreatedEnd = parseDateEnd(createdEnd);

            List<Comment> items = commentMapper.findAdminPage(
                    offset,
                    safeSize,
                    keyword,
                    movieId,
                    userId,
                    safeCreatedStart,
                    safeCreatedEnd,
                    sortBy,
                    sortOrder,
                    includeDeleted
            );
            int total = commentMapper.countAdminPage(
                    keyword,
                    movieId,
                    userId,
                    safeCreatedStart,
                    safeCreatedEnd,
                    includeDeleted
            );

            Map<String, Object> data = new HashMap<>();
            data.put("items", items);
            data.put("total", total);
            data.put("page", safePage);
            data.put("size", safeSize);
            data.put("keyword", keyword);
            data.put("movieId", movieId);
            data.put("userId", userId);
            data.put("createdStart", safeCreatedStart);
            data.put("createdEnd", safeCreatedEnd);
            data.put("sortBy", sortBy);
            data.put("sortOrder", sortOrder);
            data.put("includeDeleted", includeDeleted);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取评论列表失败", e);
            return Result.error("获取评论列表失败");
        }
    }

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

    private static LocalDateTime parseDateStart(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim()).atStartOfDay();
        } catch (Exception ignore) {
            return null;
        }
    }

    private static LocalDateTime parseDateEnd(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim()).atTime(LocalTime.of(23, 59, 59));
        } catch (Exception ignore) {
            return null;
        }
    }
}

