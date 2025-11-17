<template>
  <div class="dashboard">
    <h1>BI 分析儀表板</h1>

    <!-- 關鍵指標卡片區 -->
    <div class="metrics-cards">
      <div class="metric-card">
        <div class="metric-title">總營收</div>
        <div class="metric-value">{{ formatCurrency(dashboard.totalRevenue) }}</div>
        <div class="metric-subtitle">累計銷售金額</div>
      </div>

      <div class="metric-card">
        <div class="metric-title">總訂單數</div>
        <div class="metric-value">{{ formatNumber(dashboard.totalOrders) }}</div>
        <div class="metric-subtitle">已完成訂單</div>
      </div>

      <div class="metric-card">
        <div class="metric-title">平均訂單金額</div>
        <div class="metric-value">{{ formatCurrency(dashboard.avgOrderValue) }}</div>
        <div class="metric-subtitle">平均客單價</div>
      </div>

      <div class="metric-card">
        <div class="metric-title">總客戶數</div>
        <div class="metric-value">{{ formatNumber(dashboard.totalCustomers) }}</div>
        <div class="metric-subtitle">啟用客戶</div>
      </div>
    </div>

    <!-- 今日/本月統計 -->
    <div class="time-stats">
      <div class="stat-card">
        <h3>今日統計</h3>
        <p>訂單數：{{ formatNumber(dashboard.todayOrders) }}</p>
        <p>營收：{{ formatCurrency(dashboard.todayRevenue) }}</p>
      </div>

      <div class="stat-card">
        <h3>本月統計</h3>
        <p>訂單數：{{ formatNumber(dashboard.monthOrders) }}</p>
        <p>營收：{{ formatCurrency(dashboard.monthRevenue) }}</p>
      </div>
    </div>

    <!-- 圖表區域 -->
    <div class="charts-section">
      <!-- 銷售趨勢折線圖 -->
      <div class="chart-container">
        <h3>月度銷售趨勢</h3>
        <div id="salesTrendChart" style="width: 100%; height: 400px;"></div>
      </div>

      <!-- Top10 產品長條圖 -->
      <div class="chart-container">
        <h3>Top 10 熱銷產品</h3>
        <div id="top10ProductsChart" style="width: 100%; height: 400px;"></div>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * Dashboard 儀表板頁面
 *
 * 功能：
 * - 顯示關鍵業務指標（總營收、訂單數、平均客單價等）
 * - 顯示今日/本月統計
 * - 顯示月度銷售趨勢折線圖
 * - 顯示 Top 10 熱銷產品長條圖
 *
 * 技術：
 * - Vue3 Optional API
 * - ECharts 圖表
 * - Axios API 呼叫
 */

import * as echarts from 'echarts';
import analyticsApi from '../api/analytics.js';

export default {
  name: 'Dashboard',
  data() {
    return {
      // Dashboard 資料
      dashboard: {
        totalRevenue: 0,
        totalOrders: 0,
        avgOrderValue: 0,
        totalCustomers: 0,
        todayOrders: 0,
        todayRevenue: 0,
        monthOrders: 0,
        monthRevenue: 0,
      },
      // 載入狀態
      loading: false,
    };
  },
  mounted() {
    // 頁面載入時獲取資料
    this.loadDashboardData();
    this.loadSalesTrend();
    this.loadTop10Products();
  },
  methods: {
    /**
     * 載入 Dashboard 資料
     */
    async loadDashboardData() {
      try {
        this.loading = true;
        const data = await analyticsApi.getDashboard();
        this.dashboard = data;
      } catch (error) {
        console.error('載入 Dashboard 資料失敗：', error);
        alert('載入資料失敗，請稍後再試');
      } finally {
        this.loading = false;
      }
    },

    /**
     * 載入銷售趨勢並繪製圖表
     */
    async loadSalesTrend() {
      try {
        // 查詢最近 12 個月的月度銷售趨勢
        const params = {
          granularity: 'monthly',
          // 可以動態設定日期範圍
          // startDate: '2024-01-01',
          // endDate: '2024-12-31',
        };
        const data = await analyticsApi.getSalesTrend(params);

        // 提取資料用於 ECharts
        const months = data.map(item => item.timeDimension); // 例如：['2024-01', '2024-02', ...]
        const revenues = data.map(item => item.totalRevenue);
        const orderCounts = data.map(item => item.orderCount);

        // 繪製圖表
        this.renderSalesTrendChart(months, revenues, orderCounts);
      } catch (error) {
        console.error('載入銷售趨勢失敗：', error);
      }
    },

    /**
     * 繪製銷售趨勢折線圖
     * @param {Array} months - 月份陣列
     * @param {Array} revenues - 營收陣列
     * @param {Array} orderCounts - 訂單數陣列
     */
    renderSalesTrendChart(months, revenues, orderCounts) {
      const chartDom = document.getElementById('salesTrendChart');
      const myChart = echarts.init(chartDom);

      const option = {
        title: {
          text: '月度銷售趨勢',
        },
        tooltip: {
          trigger: 'axis',
        },
        legend: {
          data: ['營收', '訂單數'],
        },
        xAxis: {
          type: 'category',
          data: months,
        },
        yAxis: [
          {
            type: 'value',
            name: '營收（元）',
            axisLabel: {
              formatter: '{value}',
            },
          },
          {
            type: 'value',
            name: '訂單數',
            axisLabel: {
              formatter: '{value}',
            },
          },
        ],
        series: [
          {
            name: '營收',
            type: 'line',
            data: revenues,
            smooth: true,
            itemStyle: {
              color: '#5470c6',
            },
          },
          {
            name: '訂單數',
            type: 'line',
            yAxisIndex: 1,
            data: orderCounts,
            smooth: true,
            itemStyle: {
              color: '#91cc75',
            },
          },
        ],
      };

      myChart.setOption(option);
    },

    /**
     * 載入 Top 10 產品並繪製圖表
     */
    async loadTop10Products() {
      try {
        const params = { limit: 10 };
        const data = await analyticsApi.getProductRanking(params);

        // 提取資料
        const productNames = data.map(item => item.productName);
        const salesRevenues = data.map(item => item.salesRevenue);

        // 繪製圖表
        this.renderTop10ProductsChart(productNames, salesRevenues);
      } catch (error) {
        console.error('載入 Top 10 產品失敗：', error);
      }
    },

    /**
     * 繪製 Top 10 產品長條圖
     * @param {Array} productNames - 產品名稱陣列
     * @param {Array} salesRevenues - 銷售金額陣列
     */
    renderTop10ProductsChart(productNames, salesRevenues) {
      const chartDom = document.getElementById('top10ProductsChart');
      const myChart = echarts.init(chartDom);

      const option = {
        title: {
          text: 'Top 10 熱銷產品',
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow',
          },
        },
        xAxis: {
          type: 'category',
          data: productNames,
          axisLabel: {
            rotate: 45,
            interval: 0,
          },
        },
        yAxis: {
          type: 'value',
          name: '銷售金額（元）',
        },
        series: [
          {
            name: '銷售金額',
            type: 'bar',
            data: salesRevenues,
            itemStyle: {
              color: '#ee6666',
            },
          },
        ],
      };

      myChart.setOption(option);
    },

    /**
     * 格式化貨幣（加上千分位符號）
     * @param {number} value - 數值
     * @returns {string} 格式化後的字串
     */
    formatCurrency(value) {
      if (!value) return 'NT$ 0';
      return 'NT$ ' + value.toLocaleString('zh-TW', { minimumFractionDigits: 0 });
    },

    /**
     * 格式化數字（加上千分位符號）
     * @param {number} value - 數值
     * @returns {string} 格式化後的字串
     */
    formatNumber(value) {
      if (!value) return '0';
      return value.toLocaleString('zh-TW');
    },
  },
};
</script>

<style scoped>
/* Dashboard 樣式 */
.dashboard {
  padding: 20px;
}

.dashboard h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 20px;
}

/* 關鍵指標卡片 */
.metrics-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.metric-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.metric-title {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 10px;
}

.metric-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
}

.metric-subtitle {
  font-size: 12px;
  opacity: 0.8;
}

/* 時間統計卡片 */
.time-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.stat-card h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
}

.stat-card p {
  font-size: 14px;
  color: #666;
  margin: 8px 0;
}

/* 圖表區域 */
.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
}

.chart-container {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.chart-container h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
}
</style>
