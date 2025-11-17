# 技術棧選型說明

本文件詳細說明企業資料分析 BI 平台的技術選型理由、替代方案比較、以及具體使用場景。

## 目錄

- [後端技術棧](#後端技術棧)
- [前端技術棧](#前端技術棧)
- [資料存儲技術](#資料存儲技術)
- [部署與基礎設施](#部署與基礎設施)

---

## 後端技術棧

### 1. Spring Boot 3.2.0

#### 用途
Spring Boot 是本專案的後端核心框架，提供：
- 自動配置（Auto Configuration）
- 內嵌伺服器（Embedded Tomcat）
- 依賴管理（Starter Dependencies）
- 生產級監控（Actuator）

#### 為何使用
1. **企業標準**：Spring 生態是 Java 企業級開發的事實標準
2. **開發效率高**：約定優於配置，減少 80% 配置程式碼
3. **生態完善**：豐富的 Starter 和整合方案
4. **社群活躍**：問題容易找到解決方案
5. **版本穩定**：Spring Boot 3.x 基於 Spring Framework 6.x，支援 Java 17+

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Quarkus** | 啟動速度快、記憶體占用小 | 生態較新、社群較小 | BI 系統不需要極致啟動速度 |
| **Micronaut** | 編譯時注入、GraalVM 原生映像 | 學習曲線陡峭、生態不完整 | 團隊熟悉度低，維護成本高 |
| **Dropwizard** | 輕量、RESTful 優化 | 功能較少、需手動配置 | 配置繁瑣，開發效率低 |
| **Play Framework** | 異步、響應式 | Scala/Java 混合、學習成本高 | 過度設計，BI 系統不需要響應式 |

**結論**：Spring Boot 在企業環境中最成熟、穩定，團隊熟悉度高，是最佳選擇。

#### 本專案使用場景
- **REST API 開發**：`@RestController` 提供 11 個分析 API
- **依賴注入**：`@Autowired` 管理 Service、Mapper 依賴
- **定時任務**：`@Scheduled` 實現快取更新
- **配置管理**：`application.yml` 集中管理配置
- **監控端點**：`Actuator` 提供健康檢查 `/actuator/health`

---

### 2. MyBatis 3.0.3

#### 用途
MyBatis 是本專案的 ORM（物件關聯映射）框架，負責：
- SQL 映射（XML Mapper）
- 結果集映射（ResultMap）
- 動態 SQL（if, foreach 標籤）
- 快取管理（一級、二級快取）

#### 為何使用
1. **SQL 可控**：直接編寫 SQL，完全掌控查詢邏輯
2. **效能優異**：針對 BI 場景優化複雜查詢
3. **適合聚合查詢**：GROUP BY、SUM、JOIN 等統計查詢易於實現
4. **學習曲線平緩**：熟悉 SQL 即可上手
5. **調優容易**：可直接優化 SQL，而非框架抽象層

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Hibernate/JPA** | 物件導向、自動 SQL 生成 | 複雜查詢效能差、N+1 問題 | BI 系統需要複雜聚合查詢，JPA 難以優化 |
| **jOOQ** | 類型安全、SQL DSL | 學習成本高、需要程式碼生成 | 過度工程化，XML 已足夠 |
| **Spring Data JDBC** | 輕量、簡單 | 功能有限、不支援複雜查詢 | BI 查詢複雜度高，功能不足 |
| **QueryDSL** | 類型安全、易於重構 | 需要生成 Q 類、配置繁瑣 | 增加專案複雜度，XML 更直觀 |

**結論**：BI 系統的核心是複雜的聚合查詢，MyBatis 的原生 SQL 方式最適合。

#### 本專案使用場景

**範例 1：Dashboard 摘要查詢**
```xml
<!-- 聚合統計：總營收、訂單數、平均訂單金額 -->
<select id="getDashboardSummary" resultType="DashboardDTO">
    SELECT
        IFNULL(SUM(o.final_amount), 0) AS totalRevenue,
        COUNT(o.id) AS totalOrders,
        IFNULL(AVG(o.final_amount), 0) AS avgOrderValue
    FROM orders o
    WHERE o.status = 'COMPLETED'
</select>
```

**範例 2：產品銷售排行（複雜 JOIN）**
```xml
<!-- JOIN 四張表：order_items, orders, products, categories -->
<select id="getProductSalesRanking" resultType="ProductAnalysisDTO">
    SELECT
        p.id AS productId,
        p.product_name AS productName,
        c.category_name AS categoryName,
        SUM(oi.quantity) AS salesQuantity,
        SUM(oi.final_price) AS salesRevenue
    FROM order_items oi
    INNER JOIN orders o ON oi.order_id = o.id
    INNER JOIN products p ON oi.product_id = p.id
    LEFT JOIN categories c ON p.category_id = c.id
    WHERE o.status = 'COMPLETED'
    GROUP BY p.id
    ORDER BY salesRevenue DESC
    LIMIT 10
</select>
```

**為何這樣寫**：
- 使用 `INNER JOIN` 確保資料完整性
- `GROUP BY` 聚合產品銷售
- `ORDER BY + LIMIT` 取 Top 10
- 利用 `idx_product_id` 索引加速

---

### 3. Spring MVC

#### 用途
提供 RESTful API 的 MVC 架構：
- **Controller**：接收 HTTP 請求
- **Model**：DTO 資料傳輸
- **View**：JSON 格式回應（前後端分離）

#### 為何使用
1. **清晰分層**：Controller → Service → Mapper，職責明確
2. **註解驅動**：`@GetMapping`、`@PostMapping` 簡化配置
3. **參數綁定**：自動將 HTTP 參數綁定到方法參數
4. **異常處理**：`@ControllerAdvice` 統一處理錯誤
5. **跨域支援**：`@CrossOrigin` 輕鬆解決 CORS 問題

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **JAX-RS (Jersey)** | RESTful 標準、規範統一 | 配置繁瑣、生態不如 Spring | Spring MVC 更成熟、整合更好 |
| **Vert.x** | 異步、高併發 | 響應式程式設計複雜 | BI 系統不需要極高併發 |
| **Servlet 原生** | 輕量、控制權高 | 程式碼冗長、重複勞動多 | 開發效率低 |

#### 本專案使用場景

**RESTful API 設計**：
```java
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    // GET /api/analytics/dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> getDashboard() {
        // ...
    }

    // GET /api/analytics/sales/trend?granularity=monthly
    @GetMapping("/sales/trend")
    public ResponseEntity<List<SalesTrendDTO>> getSalesTrend(
        @RequestParam String granularity,
        @RequestParam(required = false) LocalDate startDate
    ) {
        // ...
    }
}
```

---

### 4. Scheduled（定時任務）

#### 用途
定時更新分析快取，提升查詢效能：
- Dashboard 快取：每 10 分鐘更新
- Top10 產品：每小時更新
- 每日分析：凌晨 02:00 更新

#### 為何使用
1. **原生支援**：Spring Boot 內建 `@Scheduled` 註解
2. **配置簡單**：使用 Cron 表達式即可
3. **執行緒池管理**：自動管理任務執行緒
4. **適合中小型專案**：功能足夠，無需引入 Quartz

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Quartz** | 功能強大、分散式支援 | 配置複雜、過度設計 | 本專案為單機部署，Scheduled 足夠 |
| **XXL-Job** | 分散式任務、視覺化管理 | 需額外部署調度中心 | 增加部署複雜度 |
| **Elastic-Job** | 分散式、彈性擴展 | 依賴 ZooKeeper | 架構過於複雜 |
| **Spring Batch** | 批次處理、事務管理 | 適合 ETL，不適合簡單定時任務 | 過度設計 |

#### 本專案使用場景

**中等複雜度排程**：

```java
@Scheduled(cron = "0 0/10 * * * *") // 每 10 分鐘
public void updateDashboardCache() {
    // 1. 查詢 Dashboard 資料
    // 2. 序列化為 JSON
    // 3. UPSERT 到 analytics_cache
}

@Scheduled(cron = "0 0 * * * *") // 每小時
public void updateTop10ProductsCache() {
    // ...
}

@Scheduled(cron = "0 0 2 * * *") // 每日 02:00
public void updateDailyAnalyticsCache() {
    // 依序更新所有快取
}
```

**為何選擇這些時間點**：
- **每 10 分鐘**：Dashboard 是使用者最常查看的頁面，需保持資料新鮮
- **每小時**：產品排行變化較慢，每小時更新平衡效能與新鮮度
- **凌晨 02:00**：業務低峰期，資料庫負載低，當日資料已完整

---

## 前端技術棧

### 5. Vue3 (Optional API)

#### 用途
前端 UI 框架，負責：
- 元件化開發
- 資料綁定
- 路由管理
- 狀態管理（輕量場景）

#### 為何使用
1. **學習曲線平緩**：Optional API 語法類似 Vue2，易於上手
2. **生態完善**：豐富的第三方庫（ECharts、Element Plus）
3. **社群活躍**：中文資料豐富
4. **漸進式框架**：可選擇性使用功能
5. **效能優異**：Virtual DOM + Proxy 響應式

#### 為何選擇 Optional API 而非 Composition API
| 特性 | Optional API | Composition API |
|------|--------------|-----------------|
| 語法 | 傳統物件風格 | 函數式風格 |
| 學習成本 | 低 | 中 |
| 程式碼組織 | 選項分類（data, methods） | 邏輯分組 |
| 適用場景 | 中小型專案、團隊熟悉度高 | 大型專案、複雜邏輯複用 |

**本專案選擇 Optional API 原因**：
- BI 系統頁面邏輯相對簡單
- 團隊熟悉度高，降低學習成本
- 適合快速開發和展示

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **React** | 生態最豐富、大型專案成熟 | JSX 學習成本、繁瑣的狀態管理 | 本專案規模不大，Vue 更簡潔 |
| **Angular** | 完整的企業級方案 | 學習曲線陡峭、TypeScript 強制 | 過於重量級 |
| **Svelte** | 編譯時優化、體積小 | 生態較新、社群較小 | 生態不成熟 |

#### 本專案使用場景

**Dashboard 頁面範例**：
```vue
<script>
export default {
  data() {
    return {
      dashboard: {}, // 響應式資料
      loading: false
    }
  },
  mounted() {
    this.loadDashboardData(); // 頁面載入時呼叫 API
  },
  methods: {
    async loadDashboardData() {
      const data = await analyticsApi.getDashboard();
      this.dashboard = data; // 更新狀態
      this.renderChart(); // 繪製圖表
    }
  }
}
</script>
```

---

### 6. ECharts 5.4

#### 用途
專業的資料視覺化圖表庫：
- 折線圖（銷售趨勢）
- 長條圖（產品排行）
- 圓餅圖（分類佔比）
- 互動式圖表

#### 為何使用
1. **專業級圖表**：企業常用的視覺化方案
2. **功能豐富**：支援 20+ 種圖表類型
3. **效能優異**：Canvas 渲染，支援大數據量
4. **高度可配置**：主題、樣式、動畫可自訂
5. **中文文件完善**：Apache 基金會專案

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Chart.js** | 輕量、簡單 | 功能有限、專業度不足 | BI 系統需要專業圖表 |
| **D3.js** | 高度自訂、靈活 | 學習曲線陡峭 | 開發成本高 |
| **Highcharts** | 功能強大 | 商業授權收費 | 成本考量 |
| **AntV G2** | 阿里出品、設計優美 | 文件不如 ECharts 完善 | 生態相對較小 |

#### 本專案使用場景

**月度銷售趨勢折線圖**：
```javascript
const option = {
  xAxis: { type: 'category', data: ['2024-01', '2024-02', ...] },
  yAxis: { type: 'value', name: '營收（元）' },
  series: [{
    name: '營收',
    type: 'line', // 折線圖適合展示趨勢
    data: [520000, 580000, ...],
    smooth: true // 平滑曲線
  }]
};
```

**Top 10 產品長條圖**：
```javascript
const option = {
  xAxis: { type: 'category', data: ['iPhone 15 Pro', 'MacBook Air', ...] },
  yAxis: { type: 'value', name: '銷售金額（元）' },
  series: [{
    name: '銷售金額',
    type: 'bar', // 長條圖適合展示排行
    data: [850000, 720000, ...]
  }]
};
```

---

## 資料存儲技術

### 7. MySQL 8.0

#### 用途
關聯式資料庫，儲存：
- 業務資料（訂單、產品、客戶）
- 分析快取（analytics_cache）
- 系統資料（使用者）

#### 為何使用
1. **成熟穩定**：20+ 年歷史，生產環境驗證
2. **SQL 標準**：支援複雜的 JOIN、聚合查詢
3. **索引完善**：B-Tree、全文索引、空間索引
4. **事務支援**：ACID 保證資料一致性
5. **社群活躍**：問題容易找到解決方案

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **MongoDB** | 靈活 Schema、水平擴展 | 不支援 JOIN、聚合查詢效能差 | BI 系統依賴複雜 JOIN |
| **PostgreSQL** | 功能更強大、JSON 支援 | 配置複雜度高 | MySQL 已足夠，團隊更熟悉 |
| **ClickHouse** | OLAP 專用、查詢極快 | 不支援事務、運維複雜 | 本專案資料量不大 |
| **Oracle** | 企業級、功能最全 | 商業授權昂貴 | 成本考量 |

**結論**：MySQL 對於中小型 BI 系統是最佳選擇。

#### 本專案使用場景

**場景 1：OLTP（線上交易處理）**
- 訂單寫入：`INSERT INTO orders`
- 客戶更新：`UPDATE customers`
- 事務保證：確保訂單和明細的一致性

**場景 2：OLAP（線上分析處理）**
- 銷售趨勢：`GROUP BY DATE(order_date)`
- 產品排行：`JOIN + SUM + ORDER BY`
- 聚合統計：`SUM、AVG、COUNT`

**為何不需要分庫分表**：
- 單表訂單量 < 100萬：MySQL 可輕鬆應對
- 查詢已優化（索引、快取）：響應時間 < 500ms
- 架構簡單：易於維護

---

### 8. analytics_cache 快取表

#### 用途
儲存預運算的分析結果：
- Dashboard 摘要
- Top 10 產品
- 月度銷售趨勢

#### 為何使用資料庫快取而非 Redis

| 特性 | MySQL analytics_cache | Redis |
|------|----------------------|-------|
| 資料持久化 | ✅ 原生支援 | ⚠️ 需額外配置 RDB/AOF |
| 查詢靈活性 | ✅ SQL 查詢、複雜篩選 | ❌ Key-Value 查詢有限 |
| 部署複雜度 | ✅ 單一資料庫 | ❌ 需額外部署 Redis |
| 資料一致性 | ✅ 事務支援 | ⚠️ 需額外處理 |
| 效能 | ✅ 10ms 內（有索引） | ✅ 1ms 內 |

**本專案選擇 MySQL 快取的原因**：
1. **架構簡單**：無需引入新的中介軟體
2. **資料持久化**：重啟不丟失
3. **查詢靈活**：可按條件查詢快取
4. **效能足夠**：10 分鐘更新頻率，查詢速度已滿足需求

**何時應考慮使用 Redis**：
- 查詢 QPS > 10000
- 需要毫秒級響應
- 需要分散式快取

---

## 部署與基礎設施

### 9. Docker + Docker Compose

#### 用途
容器化部署：
- 環境一致性
- 快速部署
- 服務編排

#### 為何使用
1. **環境隔離**：開發、測試、生產環境一致
2. **一鍵部署**：`docker-compose up -d` 啟動所有服務
3. **易於擴展**：可快速增加服務實例
4. **資源效率**：比虛擬機輕量
5. **社群支援**：事實標準的容器化方案

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Kubernetes** | 自動擴展、自我修復 | 配置複雜、運維成本高 | 單機部署不需要 K8s |
| **直接部署** | 簡單直接 | 環境不一致、部署繁瑣 | 維護成本高 |
| **虛擬機** | 隔離性強 | 資源占用大、啟動慢 | 效率低 |

#### 本專案使用場景

**docker-compose.yml 設計**：
```yaml
services:
  mysql:    # 資料庫服務
  backend:  # Spring Boot 服務（依賴 mysql）
  frontend: # Vue3 + Nginx 服務（依賴 backend）
```

**優勢**：
- 服務依賴自動管理
- 健康檢查自動重啟
- 資料持久化（Volume）

---

### 10. Rocky Linux 9.6

#### 用途
生產環境作業系統

#### 為何使用
1. **企業級**：RHEL 下游發行版，穩定性高
2. **免費**：相比 RHEL 無授權費用
3. **長期支援**：10 年生命週期
4. **相容性**：與 CentOS 高度相容
5. **社群支援**：CentOS 替代方案首選

#### 替代方案比較

| 技術 | 優勢 | 劣勢 | 為何不選 |
|------|------|------|----------|
| **Ubuntu Server** | 社群最大、套件最新 | 企業環境較少使用 | 企業偏好 RHEL 系 |
| **Debian** | 穩定、輕量 | 套件版本較舊 | 企業支援較少 |
| **CentOS** | 曾經的標準 | 已停止維護 | 不再更新 |
| **AlmaLinux** | CentOS 替代 | 社群較 Rocky 小 | Rocky 更受企業青睞 |

---

## 技術棧總結

### 完整技術棧圖

```
┌─────────────────────────────────────────────────────────┐
│  前端：Vue3 (Optional API) + ECharts 5.4 + Element Plus  │
└─────────────────────────────────────────────────────────┘
                          │ REST API (JSON)
┌─────────────────────────────────────────────────────────┐
│  後端：Spring Boot 3.2 + Spring MVC + Scheduled          │
│        MyBatis 3.0.3 + HikariCP                          │
└─────────────────────────────────────────────────────────┘
                          │ JDBC
┌─────────────────────────────────────────────────────────┐
│  資料庫：MySQL 8.0 (8 張表 + analytics_cache)            │
└─────────────────────────────────────────────────────────┘
                          │ 容器化
┌─────────────────────────────────────────────────────────┐
│  基礎設施：Docker + Docker Compose + Rocky Linux 9.6     │
└─────────────────────────────────────────────────────────┘
```

### 技術選型原則

1. **成熟穩定**：選擇經過生產環境驗證的技術
2. **易於維護**：優先選擇團隊熟悉的技術
3. **適度設計**：避免過度工程化
4. **成本可控**：優先選擇開源方案
5. **擴展性**：預留擴展空間（如未來可引入 Redis）

### 未來可擴展方向

| 技術 | 引入時機 | 用途 |
|------|----------|------|
| **Redis** | QPS > 10000 | 熱點資料快取 |
| **Elasticsearch** | 資料量 > 1000萬 | 全文檢索、日誌分析 |
| **Kafka** | 需即時資料流 | 訊息佇列、事件驅動 |
| **Kubernetes** | 需自動擴展 | 容器編排 |
| **Prometheus + Grafana** | 需監控告警 | 系統監控 |

---

**總結**：本專案的技術棧選型遵循「簡單、實用、可維護」的原則，適合中小型企業快速導入。
