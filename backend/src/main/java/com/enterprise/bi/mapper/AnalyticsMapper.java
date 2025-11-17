package com.enterprise.bi.mapper;

import com.enterprise.bi.dto.DashboardDTO;
import com.enterprise.bi.dto.ProductAnalysisDTO;
import com.enterprise.bi.dto.SalesTrendDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 分析查詢 Mapper 介面
 * 用於所有 BI 分析相關的資料庫查詢
 *
 * 功能：
 * - Dashboard 摘要查詢
 * - 銷售趨勢分析（年/月/日）
 * - 產品分析
 * - 客戶分析
 * - 地區分析
 *
 * @author Enterprise BI Team
 */
@Mapper
public interface AnalyticsMapper {

    // ============================================================
    // Dashboard 相關查詢
    // ============================================================

    /**
     * 查詢 Dashboard 摘要資料
     * 包含：總營收、總訂單數、平均訂單金額、總客戶數等
     *
     * @return Dashboard 摘要資料
     */
    DashboardDTO getDashboardSummary();

    /**
     * 查詢本日統計資料
     *
     * @param today 今日日期
     * @return 統計資料
     */
    Map<String, Object> getTodayStatistics(@Param("today") LocalDate today);

    /**
     * 查詢本月統計資料
     *
     * @param startOfMonth 月初日期
     * @param endOfMonth 月底日期
     * @return 統計資料
     */
    Map<String, Object> getMonthStatistics(@Param("startOfMonth") LocalDate startOfMonth,
                                            @Param("endOfMonth") LocalDate endOfMonth);

    // ============================================================
    // 銷售趨勢分析
    // ============================================================

    /**
     * 查詢年度銷售趨勢
     * 依年份分組統計銷售資料
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 年度銷售趨勢列表
     */
    List<SalesTrendDTO> getYearlySalesTrend(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    /**
     * 查詢月度銷售趨勢
     * 依年月分組統計銷售資料
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 月度銷售趨勢列表
     */
    List<SalesTrendDTO> getMonthlySalesTrend(@Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    /**
     * 查詢每日銷售趨勢
     * 依日期統計銷售資料
     *
     * @param startDate 開始日期
     * @param endDate 結束日期
     * @return 每日銷售趨勢列表
     */
    List<SalesTrendDTO> getDailySalesTrend(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    // ============================================================
    // 產品分析
    // ============================================================

    /**
     * 查詢產品銷售排行
     * 依銷售金額降序排列
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @param limit 限制筆數（例如：Top 10）
     * @return 產品銷售排行列表
     */
    List<ProductAnalysisDTO> getProductSalesRanking(@Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate,
                                                     @Param("limit") Integer limit);

    /**
     * 查詢按分類的產品銷售統計
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @return 分類銷售統計列表
     */
    List<Map<String, Object>> getSalesByCategory(@Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate);

    // ============================================================
    // 客戶分析
    // ============================================================

    /**
     * 查詢客戶購買排行
     * 依購買金額降序排列
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @param limit 限制筆數
     * @return 客戶購買排行列表
     */
    List<Map<String, Object>> getCustomerPurchaseRanking(@Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate,
                                                          @Param("limit") Integer limit);

    /**
     * 查詢按客戶類型的銷售統計
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @return 客戶類型銷售統計列表
     */
    List<Map<String, Object>> getSalesByCustomerType(@Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);

    // ============================================================
    // 地區分析
    // ============================================================

    /**
     * 查詢按地區的銷售統計
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @return 地區銷售統計列表
     */
    List<Map<String, Object>> getSalesByRegion(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    /**
     * 查詢地區銷售排行
     *
     * @param startDate 開始日期（可選）
     * @param endDate 結束日期（可選）
     * @param limit 限制筆數
     * @return 地區銷售排行列表
     */
    List<Map<String, Object>> getRegionSalesRanking(@Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate,
                                                     @Param("limit") Integer limit);
}
