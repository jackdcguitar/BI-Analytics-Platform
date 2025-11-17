package com.enterprise.bi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 排程配置類別
 * 啟用 Spring 定時任務功能
 *
 * 功能：
 * - 啟用 @Scheduled 註解
 * - 配置任務執行緒池（可選）
 *
 * @author Enterprise BI Team
 */
@Configuration
@EnableScheduling // 啟用定時任務
public class SchedulingConfig {
    // Spring Boot 會自動配置任務排程器
    // 如需自訂執行緒池，可在此配置

    /**
     * 自訂任務執行緒池（可選）
     *
     * 說明：
     * - 預設 Spring 使用單執行緒執行定時任務
     * - 如果有多個定時任務，建議配置執行緒池
     * - 避免任務阻塞
     */
    /*
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5); // 執行緒池大小
        scheduler.setThreadNamePrefix("scheduled-task-");
        scheduler.initialize();
        return scheduler;
    }
    */
}
