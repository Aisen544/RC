package com.lv.rc.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时触发一次爬虫任务
 */
@Slf4j
@Component
public class CrawlerStartupRunner implements ApplicationRunner {

    @Autowired
    private CrawlerScheduler crawlerScheduler;

    @Value("${rc.crawler.douban.run-on-startup:true}")
    private boolean runOnStartup;

    @Override
    public void run(ApplicationArguments args) {
        if (!runOnStartup) {
            log.info("启动时爬虫执行已关闭（rc.crawler.douban.run-on-startup=false），跳过首次爬取");
            return;
        }

        log.info("应用启动完成，准备执行一次新片爬虫任务...");
        try {
            crawlerScheduler.crawlNewMovies();
        } catch (Exception e) {
            log.error("启动时执行新片爬虫任务失败: {}", e.getMessage(), e);
        }
    }
}

