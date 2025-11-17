# REST API 文件

本文件詳細說明所有 REST API 端點、請求參數、回應格式、錯誤處理等。

## API 基礎資訊

- **Base URL**：`http://localhost:8080/api`
- **Content-Type**：`application/json`
- **認證方式**：JWT Token（未來擴展）
- **錯誤格式**：統一 JSON 格式

## API 目錄

### Dashboard API
- [GET /analytics/dashboard](#get-analyticsdashboard) - 獲取 Dashboard 摘要

### 銷售趨勢 API
- [GET /analytics/sales/trend](#get-analyticssalestrend) - 獲取銷售趨勢

### 產品分析 API
- [GET /analytics/products/ranking](#get-analyticsproductsranking) - 產品銷售排行
- [GET /analytics/products/by-category](#get-analyticsproductsby-category) - 按分類統計

### 客戶分析 API
- [GET /analytics/customers/ranking](#get-analyticscustomersranking) - 客戶購買排行
- [GET /analytics/customers/by-type](#get-analyticscustomersby-type) - 按客戶類型統計

### 地區分析 API
- [GET /analytics/regions/sales](#get-analyticsregionssales) - 按地區統計
- [GET /analytics/regions/ranking](#get-analyticsregionsranking) - 地區銷售排行

---

## Dashboard API

### GET /analytics/dashboard

獲取 Dashboard 摘要資料，包含關鍵業務指標。

#### 請求

```http
GET /api/analytics/dashboard HTTP/1.1
Host: localhost:8080
```

#### 回應

```json
{
  "totalRevenue": 5280000.00,
  "totalOrders": 210,
  "avgOrderValue": 25142.86,
  "totalCustomers": 100,
  "todayOrders": 5,
  "todayRevenue": 125000.00,
  "monthOrders": 25,
  "monthRevenue": 520000.00
}
```

#### 欄位說明

| 欄位 | 類型 | 說明 |
|------|------|------|
| totalRevenue | BigDecimal | 總營收（所有已完成訂單） |
| totalOrders | Integer | 總訂單數 |
| avgOrderValue | BigDecimal | 平均訂單金額 |
| totalCustomers | Integer | 總客戶數（啟用狀態） |
| todayOrders | Integer | 今日訂單數 |
| todayRevenue | BigDecimal | 今日營收 |
| monthOrders | Integer | 本月訂單數 |
| monthRevenue | BigDecimal | 本月營收 |

#### 業務邏輯

1. 總營收 = SUM(final_amount) WHERE status = 'COMPLETED'
2. 平均訂單金額 = 總營收 / 總訂單數
3. 今日統計 = WHERE order_date = CURDATE()
4. 本月統計 = WHERE order_date BETWEEN 月初 AND 月底

#### 效能優化

- 優先從 analytics_cache 讀取
- 快取更新頻率：每 10 分鐘
- 響應時間：< 50ms（快取命中）

---

## 銷售趨勢 API

### GET /analytics/sales/trend

獲取銷售趨勢，支援年度、月度、每日三種時間粒度。

#### 請求

```http
GET /api/analytics/sales/trend?granularity=monthly&startDate=2024-01-01&endDate=2024-12-31 HTTP/1.1
```

#### 查詢參數

| 參數 | 類型 | 必填 | 說明 | 預設值 | 範例 |
|------|------|------|------|--------|------|
| granularity | String | 否 | 時間粒度 | monthly | yearly/monthly/daily |
| startDate | Date | 否 | 開始日期 | 無 | 2024-01-01 |
| endDate | Date | 否 | 結束日期 | 無 | 2024-12-31 |

#### 回應

```json
[
  {
    "timeDimension": "2024-01",
    "orderCount": 25,
    "totalRevenue": 520000.00,
    "avgOrderValue": 20800.00
  },
  {
    "timeDimension": "2024-02",
    "orderCount": 28,
    "totalRevenue": 580000.00,
    "avgOrderValue": 20714.29
  }
]
```

#### SQL 查詢邏輯

**月度趨勢**：
```sql
SELECT
    DATE_FORMAT(order_date, '%Y-%m') AS timeDimension,
    COUNT(*) AS orderCount,
    SUM(final_amount) AS totalRevenue,
    AVG(final_amount) AS avgOrderValue
FROM orders
WHERE order_date BETWEEN #{startDate} AND #{endDate}
  AND status = 'COMPLETED'
GROUP BY DATE_FORMAT(order_date, '%Y-%m')
ORDER BY timeDimension
```

---

## 產品分析 API

### GET /analytics/products/ranking

獲取產品銷售排行，支援 Top N 查詢。

#### 請求

```http
GET /api/analytics/products/ranking?limit=10&startDate=2024-01-01 HTTP/1.1
```

#### 查詢參數

| 參數 | 類型 | 必填 | 說明 | 預設值 |
|------|------|------|------|--------|
| limit | Integer | 否 | 限制筆數 | 10 |
| startDate | Date | 否 | 開始日期 | 無 |
| endDate | Date | 否 | 結束日期 | 無 |

#### 回應

```json
[
  {
    "productId": 1,
    "productName": "iPhone 15 Pro",
    "productCode": "P001",
    "categoryName": "手機平板",
    "salesQuantity": 50,
    "salesRevenue": 850000.00,
    "orderCount": 45,
    "avgPrice": 17000.00
  }
]
```

#### 業務邏輯

1. JOIN 四張表：order_items, orders, products, categories
2. GROUP BY product_id 聚合銷售
3. ORDER BY salesRevenue DESC 排序
4. LIMIT N 取前 N 名

---

## 錯誤處理

### 錯誤回應格式

所有錯誤統一返回以下格式：

```json
{
  "timestamp": "2024-11-17T19:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "參數 'granularity' 格式錯誤"
}
```

### HTTP 狀態碼

| 狀態碼 | 說明 | 範例 |
|--------|------|------|
| 200 | 成功 | 正常返回資料 |
| 400 | 請求錯誤 | 參數格式錯誤 |
| 401 | 未授權 | Token 無效 |
| 404 | 資源不存在 | API 路徑錯誤 |
| 500 | 伺服器錯誤 | 資料庫連線失敗 |

---

## 前端呼叫範例

### Vue3 + Axios

```javascript
import analyticsApi from '@/api/analytics.js';

export default {
  data() {
    return {
      dashboard: {},
      salesTrend: []
    }
  },
  async mounted() {
    // 獲取 Dashboard
    this.dashboard = await analyticsApi.getDashboard();

    // 獲取銷售趨勢
    this.salesTrend = await analyticsApi.getSalesTrend({
      granularity: 'monthly',
      startDate: '2024-01-01',
      endDate: '2024-12-31'
    });
  }
}
```

---

## 效能基準

| API | 快取 | 平均響應時間 | QPS |
|-----|------|--------------|-----|
| Dashboard | ✅ | < 50ms | 1000+ |
| 銷售趨勢 | ❌ | 100-300ms | 500 |
| 產品排行 | ✅ (Top10) | < 50ms | 1000+ |
| 客戶排行 | ❌ | 150-400ms | 300 |

