package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.RecommendationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推荐控制器
 */
@Slf4j
@Api(tags = "推荐管理")
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    /**
     * 为用户推荐电影（混合推荐）
     */
    @ApiOperation("为用户推荐电影")
    @GetMapping("/user/{userId}")
    public Result<List<Movie>> recommendForUser(
            @ApiParam("用户ID") @PathVariable Integer userId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN) {
        log.info("为用户 {} 推荐电影，数量: {}", userId, topN);

        try {
            List<Movie> recommendations = recommendationService.recommendForUser(userId, topN);
            return Result.success(recommendations,"推荐成功" );
        } catch (Exception e) {
            log.error("推荐失败", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 为用户推荐电影（分页）
     */
    @ApiOperation("为用户推荐电影（分页）")
    @GetMapping("/user/{userId}/page")
    public Result<Map<String, Object>> recommendForUserPaged(
            @ApiParam("用户ID") @PathVariable Integer userId,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") int pageSize) {
        log.info("为用户 {} 推荐电影（分页），page: {}，pageSize: {}", userId, page, pageSize);

        try {
            int safePage = Math.max(page, 1);
            int safeSize = Math.max(pageSize, 1);
            int requestedSize = safePage * safeSize;
            int maxSize = 200;
            int topN = Math.min(requestedSize, maxSize);

            List<Movie> all = recommendationService.recommendForUser(userId, topN);
            int total = all.size();

            int fromIndex = (safePage - 1) * safeSize;
            int toIndex = Math.min(fromIndex + safeSize, total);

            List<Movie> pageList;
            if (fromIndex >= total) {
                pageList = List.of();
            } else {
                pageList = all.subList(fromIndex, toIndex);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", pageList);
            data.put("total", total);
            data.put("page", safePage);
            data.put("pageSize", safeSize);

            return Result.success(data, "推荐分页数据获取成功");
        } catch (Exception e) {
            log.error("推荐分页获取失败", e);
            return Result.error("推荐分页获取失败: " + e.getMessage());
        }
    }

    /**
     * 基于物品的协同过滤推荐
     */
    @ApiOperation("基于物品的协同过滤推荐")
    @GetMapping("/item-cf/{userId}")
    public Result<List<Movie>> recommendByItemCF(
            @ApiParam("用户ID") @PathVariable Integer userId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN) {
        log.info("为用户 {} 进行 Item-based CF 推荐，数量: {}", userId, topN);

        try {
            List<Movie> recommendations = recommendationService.recommendByItemCF(userId, topN);
            return Result.success(recommendations,"Item-based CF 推荐成功" );
        } catch (Exception e) {
            log.error("Item-based CF 推荐失败", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 基于用户的协同过滤推荐
     */
    @ApiOperation("基于用户的协同过滤推荐")
    @GetMapping("/user-cf/{userId}")
    public Result<List<Movie>> recommendByUserCF(
            @ApiParam("用户ID") @PathVariable Integer userId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN,
            @ApiParam("相似用户数量") @RequestParam(defaultValue = "10") int k) {
        log.info("为用户 {} 进行 User-based CF 推荐，数量: {}，相似用户数: {}", userId, topN, k);

        try {
            List<Movie> recommendations = recommendationService.recommendByUserCF(userId, topN, k);
            return Result.success(recommendations,"User-based CF 推荐成功" );
        } catch (Exception e) {
            log.error("User-based CF 推荐失败", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

    /**
     * 获取与指定电影相似的电影
     */
    @ApiOperation("获取相似电影")
    @GetMapping("/similar/{movieId}")
    public Result<List<Movie>> getSimilarMovies(
            @ApiParam("电影ID") @PathVariable Integer movieId,
            @ApiParam("返回数量") @RequestParam(defaultValue = "10") int topN) {
        log.info("获取与电影 {} 相似的电影，数量: {}", movieId, topN);

        try {
            List<Movie> similarMovies = recommendationService.getSimilarMovies(movieId, topN);
            return Result.success(similarMovies, "获取相似电影成功");
        } catch (Exception e) {
            log.error("获取相似电影失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }
}