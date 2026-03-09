package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Favorite;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.FavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 收藏接口
 */
@Slf4j
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 添加收藏 POST /api/favorites
     */
    @PostMapping
    public Result<Favorite> add(@RequestBody Map<String, Object> body) {
        Integer userId = toInt(body.get("userId"));
        Integer movieId = toInt(body.get("movieId"));
        if (userId == null || movieId == null) {
            return Result.error("userId 和 movieId 不能为空");
        }
        Favorite f = favoriteService.add(userId, movieId);
        return Result.success(f, "收藏成功");
    }

    /**
     * 取消收藏 DELETE /api/favorites?userId=1&movieId=2
     */
    @DeleteMapping
    public Result<Boolean> remove(
            @RequestParam Integer userId,
            @RequestParam Integer movieId) {
        boolean ok = favoriteService.remove(userId, movieId);
        return Result.success(ok, ok ? "已取消收藏" : "取消失败");
    }

    /**
     * 是否已收藏 GET /api/favorites/check?userId=1&movieId=2
     */
    @GetMapping("/check")
    public Result<Boolean> check(
            @RequestParam Integer userId,
            @RequestParam Integer movieId) {
        boolean favorited = favoriteService.isFavorited(userId, movieId);
        return Result.success(favorited);
    }

    /**
     * 当前用户收藏的电影列表 GET /api/favorites/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public Result<List<Movie>> listByUser(@PathVariable Integer userId) {
        List<Movie> list = favoriteService.findMoviesByUserId(userId);
        return Result.success(list);
    }

    private static Integer toInt(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }
}
