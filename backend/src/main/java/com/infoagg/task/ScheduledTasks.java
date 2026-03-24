package com.infoagg.task;

import com.infoagg.crawler.CrawlerService;
import com.infoagg.service.ReminderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务
 */
@Slf4j
@Component
public class ScheduledTasks {

    @Autowired
    private CrawlerService crawlerService;

    @Autowired
    private ReminderService reminderService;

    /**
     * 定时抓取信息源
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void crawlTask() {
        log.info("开始执行定时抓取任务...");
        try {
            crawlerService.crawlAllSources();
            log.info("定时抓取任务执行完成");
        } catch (Exception e) {
            log.error("定时抓取任务执行失败", e);
        }
    }

    /**
     * 定时检查并发送提醒
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void reminderTask() {
        log.debug("检查待发送提醒...");
        try {
            reminderService.processPendingReminders();
        } catch (Exception e) {
            log.error("提醒任务执行失败", e);
        }
    }

    /**
     * 每天凌晨清理过期数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupTask() {
        log.info("开始执行清理任务...");
        // TODO: 清理过期的浏览历史、已发送的提醒等
        log.info("清理任务执行完成");
    }
}
