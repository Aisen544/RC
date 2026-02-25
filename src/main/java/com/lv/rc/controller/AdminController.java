package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.schedule.CrawlerScheduler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
}