package com.enterprise.bi.controller;

import com.enterprise.bi.dto.DashboardDTO;
import com.enterprise.bi.dto.ProductAnalysisDTO;
import com.enterprise.bi.dto.SalesTrendDTO;
import com.enterprise.bi.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 分析控制器
 * 提供所有 BI 分析相關的 REST API
 *
 * API 設計原則：
 * - RESTful 風格
 * - 統一回應格式
 * - 參數驗證
 * - 異常處理
 *
 * @author Enterprise BI Team
 */
@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*") // 允許跨域請求（生產環境應限制來源）
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    // ============================================================
    // Dashboard API
    // ============================================================

    /**
     * 獲取 Dashboard 摘要資料
     *
     * API：GET /api/analytics/dashboard
     *
     * 回應範例：
     * {
     *   "totalRevenue": 5280000,
     *   "totalOrders": 210,
     *   "avgOrderValue": 25142.86,
     *   "totalCustomers": 100,
     *   "todayOrders": 5,
     *   "todayRevenue": 125000,
     *   "monthOrders": 25,
     *   "monthRevenue": 520000
     * }
     *
     * @return Dashboard 摘要資料
     */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard() {
        DashboardDTO dashboard = analyticsService.getDashboardSummary();
        return ResponseEntity.ok(dashboard);
    }

    // ============================================================
    // 銷售趨勢 API
    // ============================================================

    /**
     * 獲取銷售趨勢
     *
     * API：GET /api/analytics/sales/trend?granularity=daily&startDate=2024-01-01&endDate=2024-12-31
     *
     * 參數：
     * - granularity: 粒度（yearly, monthly, daily）
     * - startDate: 開始日期（可選）
     * - endDate: 結束日期（可選）
     *
     * @param granularity 時間粒度
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 銷售趨勢列表
     */
    @GetMapping("/sales/trend")
    public ResponseEntity<List<SalesTrendDTO>> getSalesTrend(
            @RequestParam(defaultValue = "monthly") String granularity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<SalesTrendDTO> trend;

        // 根據粒度選擇對應的查詢方法
        switch (granularity.toLowerCase()) {
            case "yearly":
                trend = analyticsService.getYearlySalesTrend(startDate, endDate);
                break;
            case "daily":
                trend = analyticsService.getDailySalesTrend(startDate, endDate);
                break;
            case "monthly":
            default:
                trend = analyticsService.getMonthlySalesTrend(startDate, endDate);
                break;
        }

        return ResponseEntity.ok(trend);
    }

    // ============================================================
    // 產品分析 API
    // ============================================================

    /**
     * 獲取產品銷售排行
     *
     * API：GET /api/analytics/products/ranking?limit=10&startDate=2024-01-01&endDate=2024-12-31
     *
     * 參數：
     * - limit: 限制筆數（預設 10）
     * - startDate: 開始日期（可選）
     * - endDate: 結束日期（可選）
     *
     * @param limit 限制筆數
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 產品銷售排行列表
     */
    @GetMapping("/products/ranking")
    public ResponseEntity<List<ProductAnalysisDTO>> getProductRanking(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<ProductAnalysisDTO> ranking = analyticsService.getProductSalesRanking(startDate, endDate, limit);
        return ResponseEntity.ok(ranking);
    }

    /**
     * 獲取按分類的銷售統計
     *
     * API：GET /api/analytics/products/by-category
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 分類銷售統計列表
     */
    @GetMapping("/products/by-category")
    public ResponseEntity<List<Map<String, Object>>> getSalesByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<Map<String, Object>> result = analyticsService.getSalesByCategory(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // ============================================================
    // 客戶分析 API
    // ============================================================

    /**
     * 獲取客戶購買排行
     *
     * API：GET /api/analytics/customers/ranking?limit=10
     *
     * @param limit 限制筆數
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 客戶購買排行列表
     */
    @GetMapping("/customers/ranking")
    public ResponseEntity<List<Map<String, Object>>> getCustomerRanking(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<Map<String, Object>> ranking = analyticsService.getCustomerPurchaseRanking(startDate, endDate, limit);
        return ResponseEntity.ok(ranking);
    }

    /**
     * 獲取按客戶類型的銷售統計
     *
     * API：GET /api/analytics/customers/by-type
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 客戶類型銷售統計列表
     */
    @GetMapping("/customers/by-type")
    public ResponseEntity<List<Map<String, Object>>> getSalesByCustomerType(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<Map<String, Object>> result = analyticsService.getSalesByCustomerType(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    // ============================================================
    // 地區分析 API
    // ============================================================

    /**
     * 獲取按地區的銷售統計
     *
     * API：GET /api/analytics/regions/sales
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 地區銷售統計列表
     */
    @GetMapping("/regions/sales")
    public ResponseEntity<List<Map<String, Object>>> getSalesByRegion(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<Map<String, Object>> result = analyticsService.getSalesByRegion(startDate, endDate);
        return ResponseEntity.ok(result);
    }

    /**
     * 獲取地區銷售排行
     *
     * API：GET /api/analytics/regions/ranking?limit=10
     *
     * @param limit 限制筆數
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 地區銷售排行列表
     */
    @GetMapping("/regions/ranking")
    public ResponseEntity<List<Map<String, Object>>> getRegionRanking(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<Map<String, Object>> ranking = analyticsService.getRegionSalesRanking(startDate, endDate, limit);
        return ResponseEntity.ok(ranking);
    }
}
