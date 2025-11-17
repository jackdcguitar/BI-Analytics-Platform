package com.enterprise.bi.scheduled;

import com.enterprise.bi.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 分析快取排程任務
 * 定期更新分析快取，提升查詢效能
 *
 * 排程策略：
 * 1. Dashboard 指標：每 10 分鐘更新（高頻查詢）
 * 2. Top10 產品：每小時更新（中頻查詢）
 * 3. 每日分析：每日 02:00 更新（低頻查詢）
 *
 * 為何使用 Scheduled：
 * - BI 系統查詢頻繁，實時查詢會造成資料庫負載
 * - 預運算可大幅提升查詢速度
 * - 分析資料允許一定程度的延遲（非即時）
 *
 * Cron 表達式說明：
 * - 格式：秒 分 時 日 月 週
 * - 0 0/10 * * * *：每 10 分鐘執行
 * - 0 0 * * * *：每小時執行
 * - 0 0 2 * * *：每日 02:00 執行
 *
 * @author Enterprise BI Team
 */
@Component
public class AnalyticsCacheScheduler {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsCacheScheduler.class);

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * 每 10 分鐘更新 Dashboard 快取
     *
     * 執行時間：每小時的 0, 10, 20, 30, 40, 50 分
     * Cron：0 0/10 * * * *
     *
     * 業務邏輯：
     * - Dashboard 是使用者最常查看的頁面
     * - 需要頻繁更新以保持資料新鮮度
     * - 但不需要完全即時（10分鐘延遲可接受）
     */
    @Scheduled(cron = "0 0/10 * * * *")
    public void updateDashboardCache() {
        logger.info("=== 開始執行：更新 Dashboard 快取（每 10 分鐘） ===");
        try {
            long startTime = System.currentTimeMillis();

            analyticsService.updateDashboardCache();

            long endTime = System.currentTimeMillis();
            logger.info("Dashboard 快取更新完成，耗時：{} ms", (endTime - startTime));
        } catch (Exception e) {
            logger.error("Dashboard 快取更新失敗", e);
        }
    }

    /**
     * 每小時更新 Top10 產品快取
     *
     * 執行時間：每小時的整點
     * Cron：0 0 * * * *
     *
     * 業務邏輯：
     * - Top10 產品是重要的分析指標
     * - 產品排行變化較慢，每小時更新即可
     * - 減少資料庫查詢壓力
     */
    @Scheduled(cron = "0 0 * * * *")
    public void updateTop10ProductsCache() {
        logger.info("=== 開始執行：更新 Top10 產品快取（每小時） ===");
        try {
            long startTime = System.currentTimeMillis();

            analyticsService.updateTop10ProductsCache();

            long endTime = System.currentTimeMillis();
            logger.info("Top10 產品快取更新完成，耗時：{} ms", (endTime - startTime));
        } catch (Exception e) {
            logger.error("Top10 產品快取更新失敗", e);
        }
    }

    /**
     * 每日 02:00 更新所有每日分析快取
     *
     * 執行時間：每日凌晨 02:00
     * Cron：0 0 2 * * *
     *
     * 業務邏輯：
     * - 在凌晨低峰時段執行，避免影響白天業務
     * - 更新所有需要每日刷新的分析指標
     * - 包含：銷售趨勢、客戶分析、地區分析等
     *
     * 為何選擇 02:00：
     * - 業務低峰期，資料庫負載低
     * - 當日資料已完整（訂單截止時間通常在 23:59）
     * - 為早上使用者提供最新資料
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void updateDailyAnalyticsCache() {
        logger.info("=== 開始執行：每日分析快取更新（凌晨 02:00） ===");
        try {
            long startTime = System.currentTimeMillis();

            // 更新 Dashboard 快取
            analyticsService.updateDashboardCache();
            logger.info("Dashboard 快取更新完成");

            // 更新 Top10 產品快取
            analyticsService.updateTop10ProductsCache();
            logger.info("Top10 產品快取更新完成");

            // 可以在這裡添加其他每日更新的快取
            // 例如：每日銷售報表、每週趨勢、每月摘要等

            long endTime = System.currentTimeMillis();
            logger.info("=== 每日分析快取更新完成，總耗時：{} ms ===", (endTime - startTime));
        } catch (Exception e) {
            logger.error("每日分析快取更新失敗", e);
        }
    }

    /**
     * 每週日凌晨 03:00 清理過期快取
     *
     * 執行時間：每週日凌晨 03:00
     * Cron：0 0 3 * * 0
     *
     * 業務邏輯：
     * - 定期清理過期的快取資料
     * - 避免快取表無限增長
     * - 釋放資料庫空間
     */
    @Scheduled(cron = "0 0 3 * * 0")
    public void cleanExpiredCache() {
        logger.info("=== 開始執行：清理過期快取（每週日凌晨 03:00） ===");
        try {
            // 清理邏輯由 CacheMapper 實作
            // int deletedCount = cacheMapper.deleteExpired();
            // logger.info("已清理 {} 筆過期快取", deletedCount);
            logger.info("過期快取清理功能待實作");
        } catch (Exception e) {
            logger.error("清理過期快取失敗", e);
        }
    }
}
