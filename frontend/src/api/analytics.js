/**
 * 分析 API 服務
 * 封裝所有與後端分析 API 的交互
 *
 * 功能：
 * - Dashboard API
 * - 銷售趨勢 API
 * - 產品分析 API
 * - 客戶分析 API
 * - 地區分析 API
 */

import axios from 'axios';

// API 基礎 URL（根據環境自動切換）
const API_BASE_URL = process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080/api';

// 建立 axios 實例
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000, // 30 秒超時
});

// 請求攔截器（可添加 Token）
apiClient.interceptors.request.use(
  (config) => {
    // 如果有 JWT token，添加到 header
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 回應攔截器（統一錯誤處理）
apiClient.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    console.error('API 請求錯誤：', error);
    return Promise.reject(error);
  }
);

export default {
  // ============================================================
  // Dashboard API
  // ============================================================

  /**
   * 獲取 Dashboard 摘要資料
   * @returns {Promise} Dashboard 資料
   */
  getDashboard() {
    return apiClient.get('/analytics/dashboard');
  },

  // ============================================================
  // 銷售趨勢 API
  // ============================================================

  /**
   * 獲取銷售趨勢
   * @param {Object} params - 查詢參數
   * @param {string} params.granularity - 時間粒度（yearly, monthly, daily）
   * @param {string} params.startDate - 開始日期（YYYY-MM-DD）
   * @param {string} params.endDate - 結束日期（YYYY-MM-DD）
   * @returns {Promise} 銷售趨勢資料
   */
  getSalesTrend(params) {
    return apiClient.get('/analytics/sales/trend', { params });
  },

  // ============================================================
  // 產品分析 API
  // ============================================================

  /**
   * 獲取產品銷售排行
   * @param {Object} params - 查詢參數
   * @param {number} params.limit - 限制筆數
   * @param {string} params.startDate - 開始日期
   * @param {string} params.endDate - 結束日期
   * @returns {Promise} 產品排行資料
   */
  getProductRanking(params) {
    return apiClient.get('/analytics/products/ranking', { params });
  },

  /**
   * 獲取按分類的銷售統計
   * @param {Object} params - 查詢參數
   * @returns {Promise} 分類銷售資料
   */
  getSalesByCategory(params) {
    return apiClient.get('/analytics/products/by-category', { params });
  },

  // ============================================================
  // 客戶分析 API
  // ============================================================

  /**
   * 獲取客戶購買排行
   * @param {Object} params - 查詢參數
   * @param {number} params.limit - 限制筆數
   * @returns {Promise} 客戶排行資料
   */
  getCustomerRanking(params) {
    return apiClient.get('/analytics/customers/ranking', { params });
  },

  /**
   * 獲取按客戶類型的銷售統計
   * @param {Object} params - 查詢參數
   * @returns {Promise} 客戶類型銷售資料
   */
  getSalesByCustomerType(params) {
    return apiClient.get('/analytics/customers/by-type', { params });
  },

  // ============================================================
  // 地區分析 API
  // ============================================================

  /**
   * 獲取按地區的銷售統計
   * @param {Object} params - 查詢參數
   * @returns {Promise} 地區銷售資料
   */
  getSalesByRegion(params) {
    return apiClient.get('/analytics/regions/sales', { params });
  },

  /**
   * 獲取地區銷售排行
   * @param {Object} params - 查詢參數
   * @param {number} params.limit - 限制筆數
   * @returns {Promise} 地區排行資料
   */
  getRegionRanking(params) {
    return apiClient.get('/analytics/regions/ranking', { params });
  },
};
