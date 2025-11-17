package com.enterprise.bi.dto;

import java.math.BigDecimal;

/**
 * Dashboard 摘要 DTO
 * 用於首頁 Dashboard 顯示的關鍵指標
 *
 * 使用場景：
 * - 首頁 Dashboard
 * - 關鍵指標概覽
 *
 * 更新頻率：
 * - 每 10 分鐘更新一次（透過 Scheduled 任務）
 *
 * @author Enterprise BI Team
 */
public class DashboardDTO {

    /**
     * 總營收（元）
     */
    private BigDecimal totalRevenue;

    /**
     * 總訂單數
     */
    private Integer totalOrders;

    /**
     * 平均訂單金額（元）
     */
    private BigDecimal avgOrderValue;

    /**
     * 總客戶數
     */
    private Integer totalCustomers;

    /**
     * 活躍客戶數（本月有下單的客戶）
     */
    private Integer activeCustomers;

    /**
     * 總產品數
     */
    private Integer totalProducts;

    /**
     * 本日訂單數
     */
    private Integer todayOrders;

    /**
     * 本日營收（元）
     */
    private BigDecimal todayRevenue;

    /**
     * 本月訂單數
     */
    private Integer monthOrders;

    /**
     * 本月營收（元）
     */
    private BigDecimal monthRevenue;

    /**
     * 月成長率（%）
     */
    private BigDecimal monthGrowthRate;

    // Getters and Setters

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getAvgOrderValue() {
        return avgOrderValue;
    }

    public void setAvgOrderValue(BigDecimal avgOrderValue) {
        this.avgOrderValue = avgOrderValue;
    }

    public Integer getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(Integer totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public Integer getActiveCustomers() {
        return activeCustomers;
    }

    public void setActiveCustomers(Integer activeCustomers) {
        this.activeCustomers = activeCustomers;
    }

    public Integer getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Integer totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Integer getTodayOrders() {
        return todayOrders;
    }

    public void setTodayOrders(Integer todayOrders) {
        this.todayOrders = todayOrders;
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public void setTodayRevenue(BigDecimal todayRevenue) {
        this.todayRevenue = todayRevenue;
    }

    public Integer getMonthOrders() {
        return monthOrders;
    }

    public void setMonthOrders(Integer monthOrders) {
        this.monthOrders = monthOrders;
    }

    public BigDecimal getMonthRevenue() {
        return monthRevenue;
    }

    public void setMonthRevenue(BigDecimal monthRevenue) {
        this.monthRevenue = monthRevenue;
    }

    public BigDecimal getMonthGrowthRate() {
        return monthGrowthRate;
    }

    public void setMonthGrowthRate(BigDecimal monthGrowthRate) {
        this.monthGrowthRate = monthGrowthRate;
    }
}
