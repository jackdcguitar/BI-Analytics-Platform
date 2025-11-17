package com.enterprise.bi.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 訂單實體類別
 * 對應資料表：orders
 *
 * 用途：
 * - 儲存訂單主要資訊
 * - 用於銷售趨勢分析、客戶分析等查詢
 *
 * 重要：
 * - order_date 是時間序列分析的核心欄位
 * - 所有趨勢分析都基於此欄位進行 GROUP BY
 *
 * @author Enterprise BI Team
 */
public class Order {

    /**
     * 訂單唯一識別碼（主鍵）
     */
    private Long id;

    /**
     * 訂單編號（業務唯一識別碼）
     */
    private String orderNo;

    /**
     * 客戶ID（外鍵關聯 customers 表）
     */
    private Long customerId;

    /**
     * 訂單日期（重要：用於時間序列分析）
     * 所有銷售趨勢分析都基於此欄位
     */
    private LocalDate orderDate;

    /**
     * 訂單總金額（元）
     */
    private BigDecimal totalAmount;

    /**
     * 折扣金額（元）
     */
    private BigDecimal discountAmount;

    /**
     * 實付金額（元）
     */
    private BigDecimal finalAmount;

    /**
     * 訂單狀態
     * PENDING: 待處理
     * CONFIRMED: 已確認
     * SHIPPED: 已出貨
     * COMPLETED: 已完成
     * CANCELLED: 已取消
     */
    private String status;

    /**
     * 付款方式
     * CASH: 現金
     * CREDIT_CARD: 信用卡
     * BANK_TRANSFER: 銀行轉帳
     */
    private String paymentMethod;

    /**
     * 備註
     */
    private String remark;

    /**
     * 建立時間
     */
    private LocalDateTime createdAt;

    /**
     * 更新時間
     */
    private LocalDateTime updatedAt;

    // 關聯屬性（非資料庫欄位）
    /**
     * 客戶名稱（關聯查詢用）
     */
    private String customerName;

    /**
     * 地區ID（透過 customer 關聯）
     */
    private Long regionId;

    /**
     * 地區名稱（關聯查詢用）
     */
    private String regionName;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getRegionId() {
        return regionId;
    }

    public void setRegionId(Long regionId) {
        this.regionId = regionId;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }
}
