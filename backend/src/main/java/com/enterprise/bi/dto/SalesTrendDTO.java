package com.enterprise.bi.dto;

import java.math.BigDecimal;

/**
 * 銷售趨勢 DTO
 * 用於銷售趨勢分析的資料傳輸
 *
 * 使用場景：
 * - 年度銷售趨勢
 * - 月度銷售趨勢
 * - 日銷售趨勢
 *
 * @author Enterprise BI Team
 */
public class SalesTrendDTO {

    /**
     * 時間維度
     * 例如：2024（年）、2024-11（月）、2024-11-17（日）
     */
    private String timeDimension;

    /**
     * 訂單數量
     */
    private Integer orderCount;

    /**
     * 總銷售金額
     */
    private BigDecimal totalRevenue;

    /**
     * 平均訂單金額
     */
    private BigDecimal avgOrderValue;

    /**
     * 成長率（與上期比較）
     * 單位：百分比（例如：15.5 表示成長 15.5%）
     */
    private BigDecimal growthRate;

    // Getters and Setters

    public String getTimeDimension() {
        return timeDimension;
    }

    public void setTimeDimension(String timeDimension) {
        this.timeDimension = timeDimension;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getAvgOrderValue() {
        return avgOrderValue;
    }

    public void setAvgOrderValue(BigDecimal avgOrderValue) {
        this.avgOrderValue = avgOrderValue;
    }

    public BigDecimal getGrowthRate() {
        return growthRate;
    }

    public void setGrowthRate(BigDecimal growthRate) {
        this.growthRate = growthRate;
    }
}
