package com.enterprise.bi.entity;

import java.time.LocalDateTime;

/**
 * 分析快取實體類別
 * 對應資料表：analytics_cache
 *
 * 用途：
 * - 儲存預運算的分析結果
 * - 減少重複查詢，提升查詢效能
 * - 透過 Scheduled 定時任務更新
 *
 * 更新策略：
 * - Dashboard 指標：每 10 分鐘更新
 * - Top10 產品：每小時更新
 * - 每日分析：每日 02:00 更新
 *
 * @author Enterprise BI Team
 */
public class AnalyticsCache {

    /**
     * 快取唯一識別碼（主鍵）
     */
    private Long id;

    /**
     * 指標名稱
     * 例如：
     * - dashboard_summary: Dashboard 摘要
     * - top10_products: Top10 產品
     * - daily_sales: 每日銷售
     * - monthly_revenue: 每月營收
     */
    private String metricName;

    /**
     * 指標鍵值
     * 用於區分不同維度的同一指標
     * 例如：
     * - 日期：2024-11-17
     * - 地區代碼：TPE
     * - 產品ID：1
     */
    private String metricKey;

    /**
     * 指標值（JSON 格式）
     * 儲存複雜的資料結構
     * 例如：
     * {"totalRevenue":5280000,"totalOrders":210,"avgOrderValue":25142.86}
     */
    private String metricValue;

    /**
     * 資料類型
     * JSON: JSON 格式
     * STRING: 字串
     * NUMBER: 數值
     */
    private String metricType;

    /**
     * 分析維度
     * daily: 每日
     * monthly: 每月
     * yearly: 每年
     * region: 地區
     * product: 產品
     * customer: 客戶
     */
    private String dimension;

    /**
     * 生成時間
     * 用於判斷快取是否過期
     */
    private LocalDateTime generatedAt;

    /**
     * 過期時間
     * NULL 表示不過期
     */
    private LocalDateTime expiredAt;

    /**
     * 建立時間
     */
    private LocalDateTime createdAt;

    /**
     * 更新時間
     */
    private LocalDateTime updatedAt;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public String getMetricKey() {
        return metricKey;
    }

    public void setMetricKey(String metricKey) {
        this.metricKey = metricKey;
    }

    public String getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(String metricValue) {
        this.metricValue = metricValue;
    }

    public String getMetricType() {
        return metricType;
    }

    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
