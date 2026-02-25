package com.lv.rc.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 爬虫定时任务调度器
 * 定时调用 Python 爬虫脚本，爬取豆瓣新上映电影
 */
@Slf4j
@Component
public class CrawlerScheduler {

    @Value("${rc.crawler.douban.enabled:true}")
    private boolean crawlerEnabled;

    @Value("${rc.crawler.douban.script-path:F:/JavaWEB/RC/crawler/main.py}")
    private String scriptPath;

    @Value("${rc.crawler.douban.python-executable:python}")
    private String pythonExecutable;

    @Value("${rc.recommendation.new-movie.timeout:300}")
    private int timeout;

    /**
     * 定时爬取新片
     * 默认每天凌晨2点执行
     * Cron 表达式：秒 分 时 日 月 周
     * "0 0 2 * * ?" 表示每天凌晨2点执行
     */
    @Scheduled(cron = "${rc.recommendation.new-movie.cron:0 0 2 * * ?}")
    public void crawlNewMovies() {
        if (!crawlerEnabled) {
            log.info("爬虫功能已禁用，跳过定时任务");
            return;
        }

        log.info("开始执行定时爬虫任务...");

        try {
            // 检查脚本文件是否存在
            File scriptFile = new File(scriptPath);
            if (!scriptFile.exists()) {
                log.error("爬虫脚本不存在: {}", scriptPath);
                return;
            }

            // 构建命令
            ProcessBuilder processBuilder = new ProcessBuilder(
                pythonExecutable,
                scriptPath
            );

            // 设置工作目录为脚本所在目录
            processBuilder.directory(scriptFile.getParentFile());

            // 合并错误流和输出流
            processBuilder.redirectErrorStream(true);

            log.info("执行命令: {} {}", pythonExecutable, scriptPath);

            // 启动进程
            Process process = processBuilder.start();

            // 读取输出
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), "UTF-8")
            );

            String line;
            while ((line = reader.readLine()) != null) {
                log.info("[爬虫] {}", line);
            }

            // 等待进程结束
            boolean finished = process.waitFor(timeout, java.util.concurrent.TimeUnit.SECONDS);

            if (!finished) {
                log.error("爬虫执行超时，强制终止进程");
                process.destroyForcibly();
            } else {
                int exitCode = process.exitValue();
                if (exitCode == 0) {
                    log.info("爬虫执行成功，退出码: {}", exitCode);
                } else {
                    log.error("爬虫执行失败，退出码: {}", exitCode);
                }
            }

        } catch (IOException e) {
            log.error("爬虫执行IO异常: {}", e.getMessage(), e);
        } catch (InterruptedException e) {
            log.error("爬虫执行被中断: {}", e.getMessage(), e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("爬虫执行异常: {}", e.getMessage(), e);
        }

        log.info("定时爬虫任务结束");
    }
}