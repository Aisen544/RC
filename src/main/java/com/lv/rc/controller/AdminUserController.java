package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.User;
import com.lv.rc.mapper.UserMapper;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.AdminAuditLogService;
import com.lv.rc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AdminAuditLogService adminAuditLogService;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/users")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isDisabled,
            @RequestParam(required = false) String createdStart,
            @RequestParam(required = false) String createdEnd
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
            List<User> users = userMapper.findAdminPage(
                    offset,
                    safeSize,
                    keyword,
                    sortBy,
                    sortOrder,
                    includeDeleted,
                    role,
                    isDisabled,
                    safeCreatedStart,
                    safeCreatedEnd
            );
            int total = userMapper.countAdminPage(
                    keyword,
                    includeDeleted,
                    role,
                    isDisabled,
                    safeCreatedStart,
                    safeCreatedEnd
            );
            users.forEach(u -> u.setPassword(null));

            Map<String, Object> data = new HashMap<>();
            data.put("items", users);
            data.put("total", total);
            data.put("page", safePage);
            data.put("size", safeSize);
            data.put("keyword", keyword);
            data.put("sortBy", sortBy);
            data.put("sortOrder", sortOrder);
            data.put("includeDeleted", includeDeleted);
            data.put("role", role);
            data.put("isDisabled", isDisabled);
            data.put("createdStart", safeCreatedStart);
            data.put("createdEnd", safeCreatedEnd);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            return Result.error("获取用户列表失败");
        }
    }

    @PutMapping("/users/{id}/disable")
    public Result<Map<String, Object>> disable(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            User target = userService.findById(id);
            if (target == null) {
                return Result.error("用户不存在");
            }
            if (Boolean.TRUE.equals(target.getIsDisabled())) {
                return Result.success(Map.of("disabled", true), "用户已处于禁用状态");
            }

            User update = new User();
            update.setId(id);
            update.setIsDisabled(true);
            userService.update(update);

            adminAuditLogService.log(
                    adminUserId,
                    "DISABLE_USER",
                    "USER",
                    id.longValue(),
                    Map.of("targetUserId", id),
                    request.getRemoteAddr()
            );

            return Result.success(Map.of("disabled", true), "禁用成功");
        } catch (Exception e) {
            log.error("禁用用户失败", e);
            return Result.error("禁用用户失败");
        }
    }

    @PutMapping("/users/{id}/enable")
    public Result<Map<String, Object>> enable(@PathVariable Integer id, HttpServletRequest request) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            User target = userService.findById(id);
            if (target == null) {
                return Result.error("用户不存在");
            }
            if (!Boolean.TRUE.equals(target.getIsDisabled())) {
                return Result.success(Map.of("disabled", false), "用户已处于启用状态");
            }

            User update = new User();
            update.setId(id);
            update.setIsDisabled(false);
            userService.update(update);

            adminAuditLogService.log(
                    adminUserId,
                    "ENABLE_USER",
                    "USER",
                    id.longValue(),
                    Map.of("targetUserId", id),
                    request.getRemoteAddr()
            );

            return Result.success(Map.of("disabled", false), "启用成功");
        } catch (Exception e) {
            log.error("启用用户失败", e);
            return Result.error("启用用户失败");
        }
    }

    @PutMapping("/users/{id}/reset-password")
    public Result<Map<String, Object>> resetPassword(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            String newPassword = body.get("newPassword") != null ? body.get("newPassword").toString() : null;
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("newPassword 不能为空");
            }

            User target = userService.findById(id);
            if (target == null) {
                return Result.error("用户不存在");
            }

            User update = new User();
            update.setId(id);
            update.setPassword(newPassword.trim());
            userService.update(update);

            adminAuditLogService.log(
                    adminUserId,
                    "RESET_PASSWORD",
                    "USER",
                    id.longValue(),
                    Map.of("targetUserId", id),
                    request.getRemoteAddr()
            );

            return Result.success(Map.of("reset", true), "重置密码成功");
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return Result.error("重置密码失败");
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

