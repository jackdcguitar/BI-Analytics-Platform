# BI 分析邏輯文件

本文件詳細說明各項分析功能的商業邏輯、SQL 實作、效能優化策略。

## 分析功能概覽

| 分析類型 | 功能 | 複雜度 | 查詢時間 |
|----------|------|--------|----------|
| Dashboard 摘要 | 關鍵指標統計 | 中 | < 50ms |
| 銷售趨勢 | 時間序列分析 | 中 | 100-300ms |
| 產品分析 | 排行、分類統計 | 高 | 200-500ms |
| 客戶分析 | 客戶價值分析 | 高 | 150-400ms |
| 地區分析 | 地區銷售對比 | 中 | 100-300ms |

---

## 1. Dashboard 摘要分析

### 商業目的
提供企業關鍵業務指標的即時監控，幫助管理層快速掌握業務狀況。

### 分析指標

#### 1.1 總營收
**定義**：所有已完成訂單的實付金額總和

**SQL 實作**：
```sql
SELECT IFNULL(SUM(final_amount), 0) AS totalRevenue
FROM orders
WHERE status = 'COMPLETED'
```

**為何這樣設計**：
- 只統計 COMPLETED 狀態：避免統計未完成訂單
- 使用 final_amount：包含折扣後的實際收款
- IFNULL 處理：空值返回 0，避免前端錯誤

#### 1.2 平均訂單金額（AOV - Average Order Value）
**定義**：總營收 / 訂單數量

**業務意義**：
- 衡量客戶消費能力
- 監控促銷活動效果
- 識別高價值訂單

**SQL 實作**：
```sql
SELECT IFNULL(AVG(final_amount), 0) AS avgOrderValue
FROM orders
WHERE status = 'COMPLETED'
```

**分析應用**：
- AOV 上升：客戶購買力提升或客單價策略有效
- AOV 下降：可能需要推廣高價商品或優化組合銷售

---

## 2. 銷售趨勢分析

### 商業目的
觀察銷售隨時間的變化趨勢，識別季節性、週期性模式。

### 2.1 年度銷售趨勢

**分析維度**：按年份聚合

**SQL 實作**：
```sql
SELECT
    YEAR(order_date) AS timeDimension,
    COUNT(*) AS orderCount,
    SUM(final_amount) AS totalRevenue,
    AVG(final_amount) AS avgOrderValue
FROM orders
WHERE status = 'COMPLETED'
  AND order_date >= #{startDate}
GROUP BY YEAR(order_date)
ORDER BY YEAR(order_date)
```

**為何使用 YEAR() 函數**：
- 自動提取年份，無需手動計算
- MySQL 會自動建立臨時欄位用於分組
- 注意：YEAR() 函數會使 order_date 索引失效

**優化方案**：
- 若日期範圍已知，使用 BETWEEN 篩選後再 YEAR()
- 減少全表掃描

### 2.2 月度銷售趨勢

**分析維度**：按年月聚合（YYYY-MM 格式）

**SQL 實作**：
```sql
SELECT
    DATE_FORMAT(order_date, '%Y-%m') AS timeDimension,
    COUNT(*) AS orderCount,
    SUM(final_amount) AS totalRevenue
FROM orders
WHERE status = 'COMPLETED'
  AND order_date BETWEEN #{startDate} AND #{endDate}
GROUP BY DATE_FORMAT(order_date, '%Y-%m')
ORDER BY timeDimension
```

**為何使用 DATE_FORMAT**：
- 格式化為 YYYY-MM，便於前端 ECharts 顯示
- GROUP BY 會產生每個月的聚合資料

**業務應用**：
- 識別銷售旺季/淡季
- 規劃庫存和行銷活動
- 預測未來銷售

---

## 3. 產品分析

### 3.1 產品銷售排行（Top N）

**商業目的**：識別暢銷產品，優化庫存和採購策略。

**SQL 實作**：
```sql
SELECT
    p.id AS productId,
    p.product_name AS productName,
    c.category_name AS categoryName,
    SUM(oi.quantity) AS salesQuantity,        -- 銷售數量
    SUM(oi.final_price) AS salesRevenue,      -- 銷售金額
    COUNT(DISTINCT o.id) AS orderCount,       -- 訂單數
    AVG(oi.unit_price) AS avgPrice            -- 平均單價
FROM order_items oi
INNER JOIN orders o ON oi.order_id = o.id
INNER JOIN products p ON oi.product_id = p.id
LEFT JOIN categories c ON p.category_id = c.id
WHERE o.status = 'COMPLETED'
GROUP BY p.id, p.product_name, c.category_name
ORDER BY salesRevenue DESC
LIMIT 10
```

**JOIN 策略解析**：

1. **order_items → orders（INNER JOIN）**
   - 目的：過濾已完成訂單
   - 為何 INNER：未完成訂單不應統計

2. **order_items → products（INNER JOIN）**
   - 目的：獲取產品名稱
   - 為何 INNER：產品必須存在

3. **products → categories（LEFT JOIN）**
   - 目的：獲取分類名稱
   - 為何 LEFT：產品可能無分類

**聚合函數說明**：

| 函數 | 用途 | 業務意義 |
|------|------|----------|
| SUM(oi.quantity) | 銷售數量 | 識別走量商品 |
| SUM(oi.final_price) | 銷售金額 | 識別高價值商品（排序依據） |
| COUNT(DISTINCT o.id) | 訂單數 | 識別高頻購買商品 |
| AVG(oi.unit_price) | 平均單價 | 分析價格策略 |

**為何按銷售金額排序而非數量**：
- 商業目標：營收最大化
- 高價低量商品可能比低價高量更有價值
- 例如：iPhone 單價高，銷售金額排名靠前

**索引使用**：
- `idx_product_id` (order_items)：GROUP BY 加速
- `idx_order_date` (orders)：日期範圍篩選加速

---

## 4. 客戶分析

### 4.1 客戶購買排行

**商業目的**：識別高價值客戶（VIP），制定精準行銷策略。

**SQL 實作**：
```sql
SELECT
    c.id AS customerId,
    c.customer_name AS customerName,
    c.customer_type AS customerType,
    r.region_name AS regionName,
    COUNT(o.id) AS orderCount,                -- 購買次數
    SUM(o.final_amount) AS totalPurchase,     -- 累計消費
    AVG(o.final_amount) AS avgOrderValue      -- 平均客單價
FROM customers c
INNER JOIN orders o ON c.id = o.customer_id
LEFT JOIN regions r ON c.region_id = r.id
WHERE o.status = 'COMPLETED'
GROUP BY c.id, c.customer_name, c.customer_type, r.region_name
ORDER BY totalPurchase DESC
LIMIT 10
```

**RFM 分析模型（未來擴展）**：

| 指標 | 說明 | SQL |
|------|------|-----|
| Recency（最近購買） | 距離最後一次購買的天數 | DATEDIFF(NOW(), MAX(order_date)) |
| Frequency（購買頻率） | 購買次數 | COUNT(o.id) |
| Monetary（消費金額） | 累計消費 | SUM(final_amount) |

---

## 5. 地區分析

### 5.1 地區銷售統計

**商業目的**：識別高銷售地區，優化配送和行銷資源分配。

**SQL 實作**：
```sql
SELECT
    r.id AS regionId,
    r.region_name AS regionName,
    COUNT(DISTINCT c.id) AS customerCount,    -- 客戶數
    COUNT(o.id) AS orderCount,                 -- 訂單數
    SUM(o.final_amount) AS totalRevenue,       -- 總營收
    AVG(o.final_amount) AS avgOrderValue       -- 平均訂單金額
FROM regions r
INNER JOIN customers c ON r.id = c.region_id
INNER JOIN orders o ON c.id = o.customer_id
WHERE o.status = 'COMPLETED'
GROUP BY r.id, r.region_name
ORDER BY totalRevenue DESC
```

**業務應用**：
- 識別高價值地區：集中行銷資源
- 分析低銷售地區：找出原因（客戶少？購買力低？）
- 地區擴展決策：優先進入高潛力地區

---

## 6. 快取策略

### 6.1 快取指標選擇

**高頻查詢指標（需快取）**：
- Dashboard 摘要：使用者每次進入系統都會查詢
- Top 10 產品：報表展示常用

**低頻查詢指標（不快取）**：
- 自訂日期範圍查詢：參數組合太多
- 細粒度客戶分析：查詢頻率低

### 6.2 快取更新策略

| 指標 | 更新頻率 | Cron 表達式 | 理由 |
|------|----------|-------------|------|
| Dashboard | 每 10 分鐘 | 0 0/10 * * * * | 高頻查詢，需保持新鮮 |
| Top10 產品 | 每小時 | 0 0 * * * * | 排行變化慢 |
| 每日分析 | 每日 02:00 | 0 0 2 * * * | 低峰期更新 |

### 6.3 快取失效場景

**主動失效**：
- Scheduled 任務定時更新
- 清理過期快取（expired_at < NOW()）

**被動失效**：
- 資料重新匯入時手動清空快取

---

## 7. 效能優化總結

### 7.1 SQL 優化技巧

1. **索引優化**
   - order_date：時間範圍查詢核心
   - product_id：GROUP BY 聚合加速
   - (order_date, status)：複合索引，覆蓋索引

2. **避免全表掃描**
   - 使用 BETWEEN 而非函數
   - WHERE 條件使用索引欄位

3. **適當使用 LIMIT**
   - Top N 查詢必加 LIMIT
   - 避免一次載入大量資料

### 7.2 查詢效能基準

| 分析類型 | 資料量 | 無索引 | 有索引 | 快取 |
|----------|--------|--------|--------|------|
| Dashboard | 100萬訂單 | 2-3s | 500ms | < 50ms |
| 銷售趨勢 | 100萬訂單 | 3-5s | 300ms | - |
| 產品排行 | 300萬明細 | 5-10s | 500ms | < 50ms (Top10) |

