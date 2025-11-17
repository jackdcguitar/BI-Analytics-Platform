package com.enterprise.bi.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 產品實體類別
 * 對應資料表：products
 *
 * 用途：
 * - 儲存產品基本資訊
 * - 用於產品分析、銷售排行等查詢
 *
 * @author Enterprise BI Team
 */
public class Product {

    /**
     * 產品唯一識別碼（主鍵）
     */
    private Long id;

    /**
     * 產品名稱
     * 例如：iPhone 15 Pro、MacBook Air M3
     */
    private String productName;

    /**
     * 產品編號（業務唯一識別碼）
     * 例如：P001、P002
     */
    private String productCode;

    /**
     * 產品分類ID（外鍵關聯 categories 表）
     */
    private Long categoryId;

    /**
     * 產品單價（元）
     */
    private BigDecimal price;

    /**
     * 產品成本（元）
     * 用於計算毛利率
     */
    private BigDecimal cost;

    /**
     * 庫存數量
     */
    private Integer stockQuantity;

    /**
     * 產品描述
     */
    private String description;

    /**
     * 狀態（1:上架, 0:下架）
     */
    private Integer status;

    /**
     * 建立時間
     */
    private LocalDateTime createdAt;

    /**
     * 更新時間
     */
    private LocalDateTime updatedAt;

    // 關聯屬性（非資料庫欄位，用於查詢時關聯）
    /**
     * 分類名稱（關聯查詢用）
     */
    private String categoryName;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
