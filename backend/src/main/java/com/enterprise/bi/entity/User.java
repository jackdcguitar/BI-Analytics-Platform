package com.enterprise.bi.entity;

import java.time.LocalDateTime;

/**
 * 使用者實體類別
 * 對應資料表：users
 *
 * 用途：
 * - 儲存系統使用者資訊
 * - 用於登入驗證、權限控制
 *
 * @author Enterprise BI Team
 */
public class User {

    /**
     * 使用者唯一識別碼（主鍵）
     */
    private Long id;

    /**
     * 使用者帳號（唯一）
     */
    private String username;

    /**
     * 密碼（BCrypt 加密）
     */
    private String password;

    /**
     * 使用者全名
     */
    private String fullName;

    /**
     * 電子郵件
     */
    private String email;

    /**
     * 角色
     * ADMIN: 系統管理員
     * MANAGER: 業務經理
     * USER: 一般使用者
     */
    private String role;

    /**
     * 狀態（1:啟用, 0:停用）
     */
    private Integer status;

    /**
     * 最後登入時間
     */
    private LocalDateTime lastLoginAt;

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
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
