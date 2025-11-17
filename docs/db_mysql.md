# MySQL 資料庫設計文件

本文件詳細說明企業資料分析 BI 平台的資料庫設計，包括表結構、索引策略、查詢優化等。

## 資料庫概覽

- **資料庫名稱**：`bi_platform`
- **字元編碼**：`utf8mb4`
- **排序規則**：`utf8mb4_unicode_ci`
- **資料表數量**：8 張
- **設計原則**：3NF（第三正規化）+ 部分反正規化（效能優化）

## ERD 關聯圖

請參閱 [diagrams.md](diagrams.md#資料庫-erd-關聯圖)

## 資料表詳細設計

### 1. regions（地區資料表）

#### 表用途
儲存銷售地區資訊，支援階層式結構（國家 → 縣市 → 區域）。

#### 欄位說明

| 欄位名 | 類型 | 約束 | 說明 | 設計理由 |
|--------|------|------|------|----------|
| id | BIGINT | PK, AUTO_INCREMENT | 地區唯一識別碼 | 使用 BIGINT 支援大量地區 |
| region_name | VARCHAR(100) | NOT NULL | 地區名稱 | 例如：台北市、新北市 |
| region_code | VARCHAR(20) | NOT NULL, UNIQUE | 地區代碼 | 例如：TPE、NTP，便於程式識別 |
| parent_id | BIGINT | NULL | 上層地區ID | 支援階層式結構，NULL 表示頂層 |
| level | INT | DEFAULT 1 | 地區層級 | 1:國家, 2:縣市, 3:區域 |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 建立時間 | 審計用途 |
| updated_at | TIMESTAMP | ON UPDATE CURRENT_TIMESTAMP | 更新時間 | 審計用途 |

#### 索引策略

| 索引名 | 類型 | 欄位 | 用途 | 查詢 Pattern |
|--------|------|------|------|--------------|
| PRIMARY | PRIMARY KEY | id | 主鍵唯一識別 | WHERE id = ? |
| uk_region_code | UNIQUE | region_code | 防止重複代碼 | WHERE region_code = ? |
| idx_parent_id | INDEX | parent_id | 階層查詢 | WHERE parent_id = ? |

**索引選擇理由**：
- `idx_parent_id`：用於查詢子地區，例如查詢「台灣」下的所有縣市
- `uk_region_code`：地區代碼是業務唯一識別，需唯一約束

#### 查詢範例

```sql
-- 查詢所有縣市（level = 2）
SELECT * FROM regions WHERE level = 2;

-- 查詢台北市下的所有區域
SELECT * FROM regions WHERE parent_id = 2;
```

#### 正規化說明
- 符合 3NF：所有欄位都依賴於主鍵
- 階層結構設計：使用 parent_id 自關聯，避免冗餘

---

### 2. orders（訂單主表）

#### 表用途
儲存訂單主要資訊，是 BI 分析的核心資料表。

#### 欄位說明

| 欄位名 | 類型 | 約束 | 說明 | 設計理由 |
|--------|------|------|------|----------|
| id | BIGINT | PK, AUTO_INCREMENT | 訂單唯一識別碼 | 支援海量訂單 |
| order_no | VARCHAR(50) | NOT NULL, UNIQUE | 訂單編號 | 業務唯一識別 |
| customer_id | BIGINT | NOT NULL, FK | 客戶ID | 關聯 customers 表 |
| order_date | DATE | NOT NULL | **訂單日期（核心欄位）** | **時間序列分析的關鍵** |
| total_amount | DECIMAL(12, 2) | NOT NULL | 訂單總金額 | 精確計算 |
| discount_amount | DECIMAL(12, 2) | DEFAULT 0.00 | 折扣金額 | 優惠分析 |
| final_amount | DECIMAL(12, 2) | NOT NULL | 實付金額 | BI 分析使用 |
| status | VARCHAR(20) | DEFAULT 'PENDING' | 訂單狀態 | PENDING/COMPLETED/CANCELLED |
| payment_method | VARCHAR(20) | NULL | 付款方式 | 分析付款偏好 |
| remark | TEXT | NULL | 備註 | 業務需求 |

#### 索引策略（重點）

| 索引名 | 類型 | 欄位 | 用途 | 查詢 Pattern | 為何需要 |
|--------|------|------|------|--------------|----------|
| PRIMARY | PRIMARY KEY | id | 主鍵 | WHERE id = ? | 快速查詢 |
| uk_order_no | UNIQUE | order_no | 防重複 | WHERE order_no = ? | 業務唯一性 |
| **idx_order_date** | **INDEX** | **order_date** | **時間序列分析** | **WHERE order_date BETWEEN ? AND ?** | **BI 查詢核心索引** |
| idx_customer_id | INDEX | customer_id | 客戶分析 | WHERE customer_id = ? | 外鍵查詢 |
| idx_status | INDEX | status | 狀態篩選 | WHERE status = 'COMPLETED' | 過濾未完成訂單 |
| **idx_order_date_status** | **COMPOSITE** | **(order_date, status)** | **複合查詢** | **WHERE order_date >= ? AND status = 'COMPLETED'** | **覆蓋索引，避免回表** |

#### 索引設計理由（詳細說明）

**1. 為何 order_date 需要索引？**
- BI 系統 90% 的查詢都包含日期範圍篩選
- 例如：查詢 2024 年所有訂單、本月訂單
- 無索引：全表掃描，100 萬筆資料需 2-3 秒
- 有索引：範圍查詢，100 萬筆資料僅需 50-100ms

**2. 為何需要 (order_date, status) 複合索引？**
```sql
-- 典型查詢：查詢指定日期範圍的已完成訂單
SELECT SUM(final_amount) FROM orders
WHERE order_date BETWEEN '2024-01-01' AND '2024-12-31'
  AND status = 'COMPLETED';
```
- 單一 `order_date` 索引：需回表查詢 status
- 複合索引 `(order_date, status)`：**覆蓋索引**，無需回表，效能提升 50%

**3. 索引順序為何是 (order_date, status)？**
- **最左前綴原則**：查詢必須包含 order_date 才能使用此索引
- BI 查詢幾乎都包含 order_date，符合使用情境
- 若順序為 (status, order_date)，則只查詢日期時無法使用索引

#### 查詢優化範例

**未優化查詢（全表掃描）**：
```sql
-- 慢查詢：未使用索引
SELECT * FROM orders WHERE YEAR(order_date) = 2024;
-- 問題：函數使索引失效
```

**優化後查詢（使用索引）**：
```sql
-- 快速查詢：使用 idx_order_date 索引
SELECT * FROM orders
WHERE order_date BETWEEN '2024-01-01' AND '2024-12-31';
```

**EXPLAIN 分析**：
```sql
EXPLAIN SELECT * FROM orders
WHERE order_date >= '2024-01-01' AND status = 'COMPLETED';

-- 結果：
-- key: idx_order_date_status（使用複合索引）
-- type: range（範圍查詢）
-- rows: 約 10000（預估掃描行數）
```

---

### 3. order_items（訂單明細表）

#### 表用途
儲存訂單的產品明細，是產品分析的核心資料表。

#### 索引策略

| 索引名 | 類型 | 欄位 | 用途 | 為何需要 |
|--------|------|------|------|----------|
| PRIMARY | PRIMARY KEY | id | 主鍵 | 唯一識別 |
| idx_order_id | INDEX | order_id | 訂單明細查詢 | WHERE order_id = ? |
| **idx_product_id** | **INDEX** | **product_id** | **產品銷售分析** | **GROUP BY product_id** |
| idx_order_product | COMPOSITE | (order_id, product_id) | 防止重複 | 同一訂單不能有重複產品 |

**重點說明**：
- `idx_product_id`：產品銷售排行的核心索引
- 使用場景：`SELECT product_id, SUM(final_price) FROM order_items GROUP BY product_id`

---

### 4. analytics_cache（分析快取表）

#### 表用途
儲存預運算的分析結果，提升查詢效能。

#### 欄位設計

| 欄位名 | 類型 | 說明 | 為何這樣設計 |
|--------|------|------|--------------|
| metric_name | VARCHAR(100) | 指標名稱 | 例如：dashboard_summary |
| metric_key | VARCHAR(200) | 指標鍵值 | 區分不同維度，例如：2024-11 |
| metric_value | TEXT | 指標值 | **JSON 格式儲存複雜資料** |
| generated_at | TIMESTAMP | 生成時間 | 判斷快取是否過期 |

#### 索引策略

| 索引名 | 類型 | 欄位 | 用途 |
|--------|------|------|------|
| uk_metric_cache | UNIQUE | (metric_name, metric_key) | 確保同一指標只有一筆快取 |
| idx_metric_name | INDEX | metric_name | 快速查詢 |

#### 為何使用 JSON 儲存？

**範例資料**：
```json
{
  "totalRevenue": 5280000,
  "totalOrders": 210,
  "avgOrderValue": 25142.86
}
```

**優勢**：
- 結構靈活：不同指標可存不同結構
- 易於擴展：新增欄位無需修改表結構
- 查詢方便：Java 直接反序列化為物件

**劣勢**：
- 無法索引內部欄位
- 查詢效能略低於關聯表

**為何選擇 JSON**：
- 快取資料僅用於讀取，不需複雜查詢
- 結構變化頻繁，JSON 更靈活

---

## 索引優化總結

### 索引設計原則

1. **選擇性高的欄位優先建索引**
   - order_date：不同日期有不同的訂單，選擇性高
   - status：只有 5 種狀態，選擇性低（不單獨建索引）

2. **高頻查詢欄位建索引**
   - order_date：幾乎所有 BI 查詢都包含
   - product_id：產品分析的核心

3. **外鍵欄位建索引**
   - customer_id、product_id、region_id
   - 加速 JOIN 查詢

4. **複合索引遵循最左前綴原則**
   - (order_date, status)：查詢必須包含 order_date
   - (metric_name, metric_key)：查詢必須包含 metric_name

### 索引維護建議

```sql
-- 定期分析索引使用情況
SELECT * FROM sys.schema_unused_indexes;

-- 重建索引（碎片整理）
OPTIMIZE TABLE orders;

-- 查看索引大小
SELECT
    table_name,
    index_name,
    ROUND(stat_value * @@innodb_page_size / 1024 / 1024, 2) AS size_mb
FROM mysql.innodb_index_stats
WHERE table_name = 'orders';
```

---

## 查詢優化策略

### 1. 避免全表掃描

**錯誤範例**：
```sql
-- 函數使索引失效
SELECT * FROM orders WHERE YEAR(order_date) = 2024;
```

**正確範例**：
```sql
-- 使用索引範圍查詢
SELECT * FROM orders
WHERE order_date BETWEEN '2024-01-01' AND '2024-12-31';
```

### 2. 使用覆蓋索引

**範例**：
```sql
-- 只查詢索引欄位，無需回表
SELECT order_date, SUM(final_amount)
FROM orders
WHERE order_date >= '2024-01-01' AND status = 'COMPLETED'
GROUP BY order_date;
```

### 3. 適當使用 LIMIT

**範例**：
```sql
-- 分頁查詢，避免一次載入大量資料
SELECT * FROM orders
ORDER BY order_date DESC
LIMIT 20 OFFSET 0;
```

### 4. EXPLAIN 分析查詢

```sql
EXPLAIN SELECT
    p.product_name,
    SUM(oi.final_price) AS sales
FROM order_items oi
JOIN orders o ON oi.order_id = o.id
JOIN products p ON oi.product_id = p.id
WHERE o.status = 'COMPLETED'
GROUP BY p.id
ORDER BY sales DESC
LIMIT 10;

-- 關鍵指標：
-- type: ref（最佳）、range（次佳）、ALL（全表掃描，需優化）
-- key: 使用的索引
-- rows: 預估掃描行數（越少越好）
```

---

## 反正規化設計（效能優化）

### 何時需要反正規化？

#### 場景 1：高頻查詢需要多表 JOIN

**問題**：
```sql
-- 需要 JOIN 4 張表
SELECT o.order_no, c.customer_name, r.region_name
FROM orders o
JOIN customers c ON o.customer_id = c.id
JOIN regions r ON c.region_id = r.id;
```

**優化方案**：
- 在 orders 表添加 customer_name、region_name 冗餘欄位
- 優勢：避免 JOIN，查詢效能提升 50%
- 劣勢：資料更新時需同步更新冗餘欄位

**本專案選擇**：
- **不採用反正規化**
- 理由：訂單量不大（< 100 萬），JOIN 效能可接受
- 保持資料一致性優先

#### 場景 2：聚合統計結果

**問題**：
```sql
-- 每次都重新計算
SELECT COUNT(*), SUM(final_amount) FROM orders;
```

**優化方案**：
- 使用 **analytics_cache** 表儲存預運算結果
- 透過 Scheduled 定時更新
- 優勢：查詢速度從 500ms 降至 10ms

**本專案採用**：✅

---

## 資料量預估與擴展方案

### 資料量預估

| 表名 | 單筆大小 | 預估筆數 | 總大小 | 索引大小 | 合計 |
|------|----------|----------|--------|----------|------|
| orders | 200 B | 100 萬 | 200 MB | 100 MB | 300 MB |
| order_items | 150 B | 300 萬 | 450 MB | 200 MB | 650 MB |
| products | 300 B | 1 萬 | 3 MB | 1 MB | 4 MB |
| customers | 250 B | 10 萬 | 25 MB | 10 MB | 35 MB |
| **總計** | - | - | **678 MB** | **311 MB** | **989 MB** |

### 何時需要分庫分表？

- 單表 > 1000 萬筆
- 查詢效能 > 3 秒
- 資料庫大小 > 100 GB

### 擴展方案

**垂直分割（按業務模組）**：
- 訂單資料庫：orders, order_items
- 產品資料庫：products, categories
- 客戶資料庫：customers, regions

**水平分割（按時間）**：
- orders_2023
- orders_2024
- orders_2025

**本專案現況**：
- 無需分庫分表
- MySQL 單機足夠應對
