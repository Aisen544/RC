package com.lv.rc.controller;

import com.lv.rc.entity.Movie;
import com.lv.rc.entity.User;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 健康检查控制器
 * 用于测试应用启动和基本功能
 */
@Slf4j
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Autowired
    private UserService userService;

    @Autowired
    private MovieService movieService;

    /**
     * 健康检查接口
     */
    @GetMapping
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "OK");
        result.put("message", "系统运行正常");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 获取系统统计信息
     */
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> result = new HashMap<>();

        try {
            int userCount = userService.count();
            int movieCount = movieService.count();

            result.put("status", "OK");
            result.put("userCount", userCount);
            result.put("movieCount", movieCount);
            result.put("timestamp", System.currentTimeMillis());

            log.info("系统统计: 用户={}, 电影={}", userCount, movieCount);
        } catch (Exception e) {
            log.error("获取系统统计失败", e);
            result.put("status", "ERROR");
            result.put("message", e.getMessage());
        }

        return result;
    }

    /**
     * 测试数据库连接
     */
    @GetMapping("/db")
    public Map<String, Object> testDatabase() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 尝试查询用户
            List<User> users = userService.findAll();
            int userCount = users.size();

            // 尝试查询电影
            List<Movie> movies = movieService.findAll();
            int movieCount = movies.size();

            result.put("status", "OK");
            result.put("message", "数据库连接正常");
            result.put("userCount", userCount);
            result.put("movieCount", movieCount);

            log.info("数据库测试通过: 用户={}, 电影={}", userCount, movieCount);
        } catch (Exception e) {
            log.error("数据库测试失败", e);
            result.put("status", "ERROR");
            result.put("message", e.getMessage());
        }

        return result;
    }
}