package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端影片列表与 CRUD（统一走 /api/admin/movies，使用管理员 JWT）。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminMovieController {

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private MovieService movieService;

    @GetMapping("/movies")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String source,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            int safePage = page == null || page < 1 ? 1 : page;
            int safeSize = size == null || size < 1 ? 20 : size;
            int offset = (safePage - 1) * safeSize;

            List<Movie> items = movieMapper.findAdminPage(
                    offset,
                    safeSize,
                    keyword,
                    source,
                    sortBy,
                    sortOrder
            );
            int total = movieMapper.countAdminPage(keyword, source);

            Map<String, Object> data = new HashMap<>();
            data.put("items", items);
            data.put("total", total);
            data.put("page", safePage);
            data.put("size", safeSize);
            data.put("keyword", keyword);
            data.put("source", source);
            data.put("sortBy", sortBy);
            data.put("sortOrder", sortOrder);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取影片列表失败", e);
            return Result.error("获取影片列表失败");
        }
    }

    @PostMapping("/movies")
    public Result<Movie> create(@RequestBody Movie movie) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            Movie created = movieService.create(movie);
            return Result.success(created, "创建成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("创建电影失败", e);
            return Result.error("创建失败");
        }
    }

    @PutMapping("/movies/{id}")
    public Result<Movie> update(@PathVariable Integer id, @RequestBody Movie movie) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            movie.setId(id);
            Movie updated = movieService.update(movie);
            return Result.success(updated, "更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新电影失败", e);
            return Result.error("更新失败");
        }
    }

    @DeleteMapping("/movies/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            boolean deleted = movieService.deleteById(id);
            if (deleted) {
                return Result.success(null, "删除成功");
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            log.error("删除电影失败", e);
            return Result.error("删除失败");
        }
    }
}
