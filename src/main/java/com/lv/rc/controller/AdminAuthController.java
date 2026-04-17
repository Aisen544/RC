package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.User;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.security.jwt.JwtService;
import com.lv.rc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员认证接口（JWT）。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            User user = userService.login(username, password);
            String role = (user.getRole() == null || user.getRole().isBlank()) ? "USER" : user.getRole().trim().toUpperCase();
            if (!"ADMIN".equals(role)) {
                return Result.error("非管理员账号，无法登录后台");
            }

            String token = jwtService.generateToken(user.getId(), role);

            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("nickname", user.getNickname());
            data.put("avatar", user.getAvatar());
            data.put("role", role);
            data.put("token", token);
            return Result.success(data, "管理员登录成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("管理员登录失败", e);
            return Result.error("登录失败，请稍后重试");
        }
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        try {
            Integer userId = JwtAuthUtils.getCurrentUserId();
            if (userId == null) {
                return Result.error("未登录");
            }

            User user = userService.findById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            String role = (user.getRole() == null || user.getRole().isBlank()) ? "USER" : user.getRole().trim().toUpperCase();

            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("nickname", user.getNickname());
            data.put("avatar", user.getAvatar());
            data.put("role", role);
            data.put("isDisabled", user.getIsDisabled());
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取管理员信息失败", e);
            return Result.error("获取管理员信息失败");
        }
    }
}

