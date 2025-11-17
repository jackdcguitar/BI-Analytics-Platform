package com.enterprise.bi.service;

import com.enterprise.bi.dto.DashboardDTO;
import com.enterprise.bi.dto.ProductAnalysisDTO;
import com.enterprise.bi.dto.SalesTrendDTO;
import com.enterprise.bi.entity.AnalyticsCache;
import com.enterprise.bi.mapper.AnalyticsMapper;
import com.enterprise.bi.mapper.CacheMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * 分析服務類別
 * 提供所有 BI 分析功能的業務邏輯
 *
 * 功能：
 * - Dashboard 摘要查詢
 * - 銷售趨勢分析
 * - 產品分析
 * - 客戶分析
 * - 地區分析
 * - 快取管理
 *
 * 快取策略：
 * - 優先從快取讀取
 * - 快取不存在或過期時，執行資料庫查詢
 * - 透過 Scheduled 任務定期更新快取
 *
 * @author Enterprise BI Team
 */
@Service
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

    @Autowired
    private AnalyticsMapper analyticsMapper;

    @Autowired
    private CacheMapper cacheMapper;

    @Autowired
    private ObjectMapper objectMapper;

    // ============================================================
    // Dashboard 相關
    // ============================================================

    /**
     * 獲取 Dashboard 摘要資料
     *
     * 商業邏輯：
     * 1. 先從快取讀取
     * 2. 快取不存在則查詢資料庫
     * 3. 合併本日、本月資料
     *
     * @return Dashboard 摘要
     */
    public DashboardDTO getDashboardSummary() {
        logger.info("查詢 Dashboard 摘要資料");

        // 嘗試從快取讀取
        DashboardDTO result = getDashboardFromCache();
        if (result != null) {
            logger.info("從快取讀取 Dashboard 資料");
            return result;
        }

        // 快取不存在，從資料庫查詢
        logger.info("快取不存在，從資料庫查詢 Dashboard 資料");
        result = analyticsMapper.getDashboardSummary();

        // 查詢本日資料
        LocalDate today = LocalDate.now();
        Map<String, Object> todayStats = analyticsMapper.getTodayStatistics(today);
        if (todayStats != null) {
            result.setTodayOrders(todayStats.get("todayOrders") != null ?
                    ((Number) todayStats.get("todayOrders")).intValue() : 0);
            result.setTodayRevenue(todayStats.get("todayRevenue") != null ?
                    new java.math.BigDecimal(todayStats.get("todayRevenue").toString()) : java.math.BigDecimal.ZERO);
        }

        // 查詢本月資料
        LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
        Map<String, Object> monthStats = analyticsMapper.getMonthStatistics(startOfMonth, endOfMonth);
        if (monthStats != null) {
            result.setMonthOrders(monthStats.get("monthOrders") != null ?
                    ((Number) monthStats.get("monthOrders")).intValue() : 0);
            result.setMonthRevenue(monthStats.get("monthRevenue") != null ?
                    new java.math.BigDecimal(monthStats.get("monthRevenue").toString()) : java.math.BigDecimal.ZERO);
        }

        return result;
    }

    /**
     * 從快取讀取 Dashboard 資料
     */
    private DashboardDTO getDashboardFromCache() {
        try {
            AnalyticsCache cache = cacheMapper.findByMetricNameAndKey("dashboard_summary", "current");
            if (cache != null) {
                return objectMapper.readValue(cache.getMetricValue(), DashboardDTO.class);
            }
        } catch (Exception e) {
            logger.error("從快取讀取 Dashboard 資料失敗", e);
        }
        return null;
    }

    // ============================================================
    // 銷售趨勢分析
    // ============================================================

    /**
     * 獲取年度銷售趨勢
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 年度銷售趨勢列表
     */
    public List<SalesTrendDTO> getYearlySalesTrend(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢年度銷售趨勢：{} 到 {}", startDate, endDate);
        return analyticsMapper.getYearlySalesTrend(startDate, endDate);
    }

    /**
     * 獲取月度銷售趨勢
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 月度銷售趨勢列表
     */
    public List<SalesTrendDTO> getMonthlySalesTrend(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢月度銷售趨勢：{} 到 {}", startDate, endDate);
        return analyticsMapper.getMonthlySalesTrend(startDate, endDate);
    }

    /**
     * 獲取每日銷售趨勢
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 每日銷售趨勢列表
     */
    public List<SalesTrendDTO> getDailySalesTrend(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢每日銷售趨勢：{} 到 {}", startDate, endDate);
        return analyticsMapper.getDailySalesTrend(startDate, endDate);
    }

    // ============================================================
    // 產品分析
    // ============================================================

    /**
     * 獲取產品銷售排行
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @param limit 限制筆數
     * @return 產品銷售排行列表
     */
    public List<ProductAnalysisDTO> getProductSalesRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        logger.info("查詢產品銷售排行：Top {}", limit);

        // 嘗試從快取讀取 Top 10
        if (limit != null && limit == 10 && startDate == null && endDate == null) {
            List<ProductAnalysisDTO> cached = getTop10ProductsFromCache();
            if (cached != null && !cached.isEmpty()) {
                logger.info("從快取讀取 Top 10 產品");
                return cached;
            }
        }

        return analyticsMapper.getProductSalesRanking(startDate, endDate, limit);
    }

    /**
     * 從快取讀取 Top 10 產品
     */
    private List<ProductAnalysisDTO> getTop10ProductsFromCache() {
        try {
            AnalyticsCache cache = cacheMapper.findByMetricNameAndKey("top10_products", "current");
            if (cache != null) {
                return objectMapper.readValue(cache.getMetricValue(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, ProductAnalysisDTO.class));
            }
        } catch (Exception e) {
            logger.error("從快取讀取 Top 10 產品失敗", e);
        }
        return null;
    }

    /**
     * 獲取按分類的銷售統計
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 分類銷售統計列表
     */
    public List<Map<String, Object>> getSalesByCategory(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢按分類的銷售統計");
        return analyticsMapper.getSalesByCategory(startDate, endDate);
    }

    // ============================================================
    // 客戶分析
    // ============================================================

    /**
     * 獲取客戶購買排行
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @param limit 限制筆數
     * @return 客戶購買排行列表
     */
    public List<Map<String, Object>> getCustomerPurchaseRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        logger.info("查詢客戶購買排行：Top {}", limit);
        return analyticsMapper.getCustomerPurchaseRanking(startDate, endDate, limit);
    }

    /**
     * 獲取按客戶類型的銷售統計
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 客戶類型銷售統計列表
     */
    public List<Map<String, Object>> getSalesByCustomerType(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢按客戶類型的銷售統計");
        return analyticsMapper.getSalesByCustomerType(startDate, endDate);
    }

    // ============================================================
    // 地區分析
    // ============================================================

    /**
     * 獲取按地區的銷售統計
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 地區銷售統計列表
     */
    public List<Map<String, Object>> getSalesByRegion(LocalDate startDate, LocalDate endDate) {
        logger.info("查詢按地區的銷售統計");
        return analyticsMapper.getSalesByRegion(startDate, endDate);
    }

    /**
     * 獲取地區銷售排行
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @param limit 限制筆數
     * @return 地區銷售排行列表
     */
    public List<Map<String, Object>> getRegionSalesRanking(LocalDate startDate, LocalDate endDate, Integer limit) {
        logger.info("查詢地區銷售排行：Top {}", limit);
        return analyticsMapper.getRegionSalesRanking(startDate, endDate, limit);
    }

    // ============================================================
    // 快取管理（供 Scheduled 任務使用）
    // ============================================================

    /**
     * 更新 Dashboard 快取
     * 由 Scheduled 任務定期呼叫
     */
    public void updateDashboardCache() {
        logger.info("更新 Dashboard 快取");
        try {
            DashboardDTO dashboard = analyticsMapper.getDashboardSummary();

            // 查詢本日資料
            LocalDate today = LocalDate.now();
            Map<String, Object> todayStats = analyticsMapper.getTodayStatistics(today);
            if (todayStats != null) {
                dashboard.setTodayOrders(todayStats.get("todayOrders") != null ?
                        ((Number) todayStats.get("todayOrders")).intValue() : 0);
                dashboard.setTodayRevenue(todayStats.get("todayRevenue") != null ?
                        new java.math.BigDecimal(todayStats.get("todayRevenue").toString()) : java.math.BigDecimal.ZERO);
            }

            // 查詢本月資料
            LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
            LocalDate endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
            Map<String, Object> monthStats = analyticsMapper.getMonthStatistics(startOfMonth, endOfMonth);
            if (monthStats != null) {
                dashboard.setMonthOrders(monthStats.get("monthOrders") != null ?
                        ((Number) monthStats.get("monthOrders")).intValue() : 0);
                dashboard.setMonthRevenue(monthStats.get("monthRevenue") != null ?
                        new java.math.BigDecimal(monthStats.get("monthRevenue").toString()) : java.math.BigDecimal.ZERO);
            }

            // 儲存到快取
            AnalyticsCache cache = new AnalyticsCache();
            cache.setMetricName("dashboard_summary");
            cache.setMetricKey("current");
            cache.setMetricValue(objectMapper.writeValueAsString(dashboard));
            cache.setMetricType("JSON");
            cache.setDimension("daily");
            cache.setGeneratedAt(java.time.LocalDateTime.now());

            cacheMapper.upsert(cache);
            logger.info("Dashboard 快取更新成功");
        } catch (JsonProcessingException e) {
            logger.error("更新 Dashboard 快取失敗", e);
        }
    }

    /**
     * 更新 Top 10 產品快取
     * 由 Scheduled 任務定期呼叫
     */
    public void updateTop10ProductsCache() {
        logger.info("更新 Top 10 產品快取");
        try {
            List<ProductAnalysisDTO> top10 = analyticsMapper.getProductSalesRanking(null, null, 10);

            AnalyticsCache cache = new AnalyticsCache();
            cache.setMetricName("top10_products");
            cache.setMetricKey("current");
            cache.setMetricValue(objectMapper.writeValueAsString(top10));
            cache.setMetricType("JSON");
            cache.setDimension("product");
            cache.setGeneratedAt(java.time.LocalDateTime.now());

            cacheMapper.upsert(cache);
            logger.info("Top 10 產品快取更新成功");
        } catch (JsonProcessingException e) {
            logger.error("更新 Top 10 產品快取失敗", e);
        }
    }
}
