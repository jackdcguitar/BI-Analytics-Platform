package com.enterprise.bi.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客戶實體類別
 * 對應資料表：customers
 *
 * 用途：
 * - 儲存客戶基本資訊
 * - 用於客戶分析、地區分析等查詢
 *
 * @author Enterprise BI Team
 */
public class Customer {

    /**
     * 客戶唯一識別碼（主鍵）
     */
    private Long id;

    /**
     * 客戶姓名
     */
    private String customerName;

    /**
     * 客戶編號（業務唯一識別碼）
     */
    private String customerCode;

    /**
     * 電子郵件
     */
    private String email;

    /**
     * 聯絡電話
     */
    private String phone;

    /**
     * 所屬地區ID（外鍵關聯 regions 表）
     */
    private Long regionId;

    /**
     * 客戶類型
     * VIP: VIP客戶
     * GENERAL: 一般客戶
     * ENTERPRISE: 企業客戶
     */
    private String customerType;

    /**
     * 信用額度
     */
    private BigDecimal creditLimit;

    /**
     * 狀態（1:啟用, 0:停用）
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

    // 關聯屬性（非資料庫欄位）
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Long getRegionId() {
        return regionId;
    }

    public void setRegionId(Long regionId) {
        this.regionId = regionId;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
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

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }
}
