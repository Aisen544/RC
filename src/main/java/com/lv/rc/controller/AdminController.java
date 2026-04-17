package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.AdminAuditLogService;
import com.lv.rc.service.MovieService;
import com.lv.rc.schedule.CrawlerScheduler;
import com.lv.rc.service.MoviePosterEnrichService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员控制器
 * 提供爬虫管理等管理接口
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private CrawlerScheduler crawlerScheduler;

    @Autowired
    private MoviePosterEnrichService moviePosterEnrichService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private AdminAuditLogService adminAuditLogService;

    /**
     * 手动触发爬虫
     *
     * @return 执行结果
     */
    @PostMapping("/crawler/trigger")
    public Result<Map<String, Object>> triggerCrawler() {
        log.info("收到手动触发爬虫请求");

        Map<String, Object> result = new HashMap<>();

        try {
            // 调用爬虫调度器的定时任务方法
            crawlerScheduler.crawlNewMovies();

            result.put("success", true);
            result.put("message", "爬虫执行成功");
            result.put("timestamp", System.currentTimeMillis());

            log.info("手动触发爬虫成功");
            return Result.success(result);
        } catch (Exception e) {
            log.error("手动触发爬虫失败", e);

            result.put("success", false);
            result.put("message", "爬虫执行失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            result.put("timestamp", System.currentTimeMillis());

            return Result.error("爬虫执行失败: " + e.getMessage());
        }
    }

    /**
     * 获取爬虫状态
     *
     * @return 爬虫状态信息
     */
    @GetMapping("/crawler/status")
    public Result<Map<String, Object>> getCrawlerStatus() {
        log.info("收到获取爬虫状态请求");

        Map<String, Object> status = new HashMap<>();
        // 这里可以添加更多爬虫状态信息
        // 例如：上次执行时间、下次执行时间、执行状态等

        status.put("enabled", true);
        status.put("lastExecution", "定时任务执行中");
        status.put("message", "爬虫状态正常");
        status.put("timestamp", System.currentTimeMillis());

        return Result.success(status);
    }

    /**
     * 为没有海报的电影批量补全海报
     *
     * @param limit 本次最多处理的电影数量（可选，默认 50）
     * @return 补全结果
     */
    @PostMapping("/movies/enrich-posters")
    public Result<Map<String, Object>> enrichMoviePosters(@RequestParam(name = "limit", defaultValue = "50") int limit) {
        log.info("收到电影海报补全请求，limit={}", limit);

        Map<String, Object> result = new HashMap<>();
        try {
            int updated = moviePosterEnrichService.enrichMissingPosters(limit);
            result.put("success", true);
            result.put("updated", updated);
            result.put("limit", limit);
            result.put("timestamp", System.currentTimeMillis());
            return Result.success(result, "电影海报补全完成");
        } catch (Exception e) {
            log.error("电影海报补全失败", e);
            result.put("success", false);
            result.put("error", e.getClass().getSimpleName());
            result.put("message", e.getMessage());
            result.put("timestamp", System.currentTimeMillis());
            return Result.error("电影海报补全失败: " + e.getMessage());
        }
    }

    /**
     * 新增影片数量统计（按 movie.created_at）
     *
     * 使用方式：
     * - GET /api/admin/movies/new-count?days=7
     * - GET /api/admin/movies/new-count?start=2026-04-01&end=2026-04-16
     */
    @GetMapping("/movies/new-count")
    public Result<Map<String, Object>> getNewMovieCount(
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            HttpServletRequest request
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            int count;
            LocalDateTime startAt = null;
            LocalDateTime endAt = null;
            Integer usedDays = null;

            if (start != null && end != null) {
                LocalDate s = LocalDate.parse(start);
                LocalDate e = LocalDate.parse(end);
                startAt = s.atStartOfDay();
                endAt = e.atTime(LocalTime.of(23, 59, 59));
                count = movieService.countNewMoviesBetween(startAt, endAt);
            } else {
                int safeDays = (days == null || days <= 0) ? 7 : days;
                usedDays = safeDays;
                startAt = LocalDateTime.now().minusDays(safeDays);
                count = movieService.countNewMoviesSince(startAt);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("count", count);
            data.put("days", usedDays);
            data.put("start", startAt);
            data.put("end", endAt);

            Map<String, Object> meta = new HashMap<>();
            meta.put("count", count);
            meta.put("days", usedDays);
            meta.put("start", startAt);
            meta.put("end", endAt);

            adminAuditLogService.log(
                    adminUserId,
                    "NEW_MOVIES_COUNT",
                    "MOVIE",
                    null,
                    meta,
                    request.getRemoteAddr()
            );

            return Result.success(data, "查询成功");
        } catch (Exception e) {
            log.error("新增影片数量统计失败", e);
            return Result.error("新增影片数量统计失败");
        }
    }
}