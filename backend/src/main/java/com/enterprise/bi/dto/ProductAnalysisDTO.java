package com.enterprise.bi.dto;

import java.math.BigDecimal;

/**
 * 產品分析 DTO
 * 用於產品銷售分析的資料傳輸
 *
 * 使用場景：
 * - 產品銷售排行
 * - 產品銷售統計
 * - Top10 產品分析
 *
 * @author Enterprise BI Team
 */
public class ProductAnalysisDTO {

    /**
     * 產品ID
     */
    private Long productId;

    /**
     * 產品名稱
     */
    private String productName;

    /**
     * 產品編號
     */
    private String productCode;

    /**
     * 分類名稱
     */
    private String categoryName;

    /**
     * 銷售數量
     */
    private Integer salesQuantity;

    /**
     * 銷售金額
     */
    private BigDecimal salesRevenue;

    /**
     * 訂單數量
     */
    private Integer orderCount;

    /**
     * 平均單價
     */
    private BigDecimal avgPrice;

    /**
     * 銷售佔比（%）
     */
    private BigDecimal salesPercentage;

    // Getters and Setters

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getSalesQuantity() {
        return salesQuantity;
    }

    public void setSalesQuantity(Integer salesQuantity) {
        this.salesQuantity = salesQuantity;
    }

    public BigDecimal getSalesRevenue() {
        return salesRevenue;
    }

    public void setSalesRevenue(BigDecimal salesRevenue) {
        this.salesRevenue = salesRevenue;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public void setAvgPrice(BigDecimal avgPrice) {
        this.avgPrice = avgPrice;
    }

    public BigDecimal getSalesPercentage() {
        return salesPercentage;
    }

    public void setSalesPercentage(BigDecimal salesPercentage) {
        this.salesPercentage = salesPercentage;
    }
}
