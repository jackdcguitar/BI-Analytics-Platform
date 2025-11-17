# 系統圖表文件

本文件包含企業資料分析 BI 平台的所有系統架構圖、流程圖、關聯圖等。

## 目錄

- [系統架構圖](#系統架構圖)
- [資料庫 ERD 關聯圖](#資料庫-erd-關聯圖)
- [API 呼叫流程圖](#api-呼叫流程圖)
- [Service 模組關係圖](#service-模組關係圖)
- [快取查詢流程圖](#快取查詢流程圖)
- [Scheduled 排程流程圖](#scheduled-排程流程圖)
- [資料流向圖](#資料流向圖)
- [JWT 認證流程圖](#jwt-認證流程圖)

---

## 系統架構圖

本圖展示整體系統的三層架構：前端展示層、後端業務層、資料存儲層。

```mermaid
graph TB
    subgraph "前端展示層 (Frontend Layer)"
        A[Vue3 應用程式] --> A1[Dashboard 儀表板]
        A --> A2[產品分析頁面]
        A --> A3[客戶分析頁面]
        A --> A4[地區分析頁面]
        A1 --> A5[ECharts 圖表引擎]
        A2 --> A5
        A3 --> A5
        A4 --> A5
    end

    subgraph "API 閘道層 (API Gateway)"
        B[Axios HTTP Client]
        B1[請求攔截器<br/>Token 注入]
        B2[回應攔截器<br/>錯誤處理]
    end

    subgraph "後端業務層 (Backend Layer)"
        C[Spring Boot 3.2.0]
        C --> C1[Controller 層<br/>REST API]
        C --> C2[Service 層<br/>業務邏輯]
        C --> C3[Scheduled 層<br/>定時任務]
        C --> C4[Security 層<br/>JWT 認證]

        C1 --> C5[AnalyticsController<br/>11 個 API]
        C2 --> C6[AnalyticsService<br/>分析邏輯]
        C2 --> C7[CacheService<br/>快取管理]
        C3 --> C8[AnalyticsCacheScheduler<br/>3 個定時任務]
    end

    subgraph "資料存取層 (Data Access Layer)"
        D[MyBatis 3.0.3]
        D --> D1[AnalyticsMapper<br/>分析查詢]
        D --> D2[CacheMapper<br/>快取操作]
        D --> D3[UserMapper<br/>使用者管理]
    end

    subgraph "資料存儲層 (Data Storage Layer)"
        E[(MySQL 8.0<br/>bi_platform)]
        E --> E1[業務資料表<br/>7 張]
        E --> E2[快取資料表<br/>1 張]
        E1 --> E3[orders<br/>訂單主表]
        E1 --> E4[order_items<br/>訂單明細]
        E1 --> E5[products<br/>產品資料]
        E1 --> E6[customers<br/>客戶資料]
        E2 --> E7[analytics_cache<br/>分析快取]
    end

    subgraph "基礎設施層 (Infrastructure Layer)"
        F[Docker 容器化]
        F --> F1[MySQL Container<br/>資料庫容器]
        F --> F2[Backend Container<br/>Spring Boot]
        F --> F3[Frontend Container<br/>Nginx + Vue3]
    end

    A5 -->|HTTP/HTTPS| B
    B -->|REST API| C1
    C1 -->|呼叫| C2
    C2 -->|查詢| D
    C3 -->|定時更新| D2
    D -->|SQL 查詢| E
    C4 -.->|驗證| C1

    style A fill:#e1f5ff
    style C fill:#fff4e6
    style E fill:#f3e5f5
    style F fill:#e8f5e9
```

**架構說明**：

1. **前端展示層**：使用 Vue3 + ECharts，負責資料視覺化
2. **API 閘道層**：Axios 處理 HTTP 請求，統一攔截和錯誤處理
3. **後端業務層**：Spring Boot 提供 RESTful API，分層清晰
4. **資料存取層**：MyBatis 處理資料庫操作，使用 XML 配置 SQL
5. **資料存儲層**：MySQL 存儲業務資料和快取資料
6. **基礎設施層**：Docker 容器化部署，環境一致性

---

## 資料庫 ERD 關聯圖

本圖展示 8 張資料表之間的關聯關係，包括主鍵、外鍵、一對多關係。

```mermaid
erDiagram
    REGIONS ||--o{ CUSTOMERS : "一對多"
    CATEGORIES ||--o{ PRODUCTS : "一對多"
    CUSTOMERS ||--o{ ORDERS : "一對多"
    PRODUCTS ||--o{ ORDER_ITEMS : "一對多"
    ORDERS ||--o{ ORDER_ITEMS : "一對多"

    REGIONS {
        bigint id PK "地區ID"
        varchar region_name "地區名稱"
        varchar region_code UK "地區代碼"
        bigint parent_id FK "上層地區ID"
        int level "地區層級"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    CATEGORIES {
        bigint id PK "分類ID"
        varchar category_name "分類名稱"
        varchar category_code UK "分類代碼"
        text description "分類描述"
        bigint parent_id FK "上層分類ID"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    PRODUCTS {
        bigint id PK "產品ID"
        varchar product_name "產品名稱"
        varchar product_code UK "產品編號"
        bigint category_id FK "分類ID"
        decimal price "產品單價"
        decimal cost "產品成本"
        int stock_quantity "庫存數量"
        text description "產品描述"
        tinyint status "狀態"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    CUSTOMERS {
        bigint id PK "客戶ID"
        varchar customer_name "客戶姓名"
        varchar customer_code UK "客戶編號"
        varchar email "電子郵件"
        varchar phone "聯絡電話"
        bigint region_id FK "所屬地區ID"
        varchar customer_type "客戶類型"
        decimal credit_limit "信用額度"
        tinyint status "狀態"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    ORDERS {
        bigint id PK "訂單ID"
        varchar order_no UK "訂單編號"
        bigint customer_id FK "客戶ID"
        date order_date "訂單日期(索引)"
        decimal total_amount "訂單總金額"
        decimal discount_amount "折扣金額"
        decimal final_amount "實付金額"
        varchar status "訂單狀態"
        varchar payment_method "付款方式"
        text remark "備註"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    ORDER_ITEMS {
        bigint id PK "明細ID"
        bigint order_id FK "訂單ID"
        bigint product_id FK "產品ID(索引)"
        int quantity "購買數量"
        decimal unit_price "單價"
        decimal discount_rate "折扣率"
        decimal subtotal "小計金額"
        decimal final_price "折扣後金額"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    ANALYTICS_CACHE {
        bigint id PK "快取ID"
        varchar metric_name "指標名稱(索引)"
        varchar metric_key "指標鍵值(索引)"
        text metric_value "指標值(JSON)"
        varchar metric_type "資料類型"
        varchar dimension "分析維度"
        timestamp generated_at "生成時間"
        timestamp expired_at "過期時間"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }

    USERS {
        bigint id PK "使用者ID"
        varchar username UK "使用者帳號"
        varchar password "密碼(BCrypt)"
        varchar full_name "使用者全名"
        varchar email "電子郵件"
        varchar role "角色"
        tinyint status "狀態"
        timestamp last_login_at "最後登入時間"
        timestamp created_at "建立時間"
        timestamp updated_at "更新時間"
    }
```

**關聯說明**：

- **REGIONS ↔ CUSTOMERS**：一個地區有多個客戶
- **CATEGORIES ↔ PRODUCTS**：一個分類有多個產品
- **CUSTOMERS ↔ ORDERS**：一個客戶有多筆訂單
- **ORDERS ↔ ORDER_ITEMS**：一筆訂單有多個明細
- **PRODUCTS ↔ ORDER_ITEMS**：一個產品可出現在多個訂單明細中
- **ANALYTICS_CACHE**：獨立表，無外鍵關聯，用於快取分析結果
- **USERS**：獨立表，用於系統登入

---

## API 呼叫流程圖

展示前端呼叫後端 API 的完整流程，包括攔截器、認證、資料處理。

```mermaid
sequenceDiagram
    participant User as 使用者
    participant Vue as Vue3 元件
    participant Axios as Axios 攔截器
    participant Controller as Spring Controller
    participant Service as Service 層
    participant Cache as 快取檢查
    participant Mapper as MyBatis Mapper
    participant DB as MySQL 資料庫

    User->>Vue: 1. 開啟 Dashboard 頁面
    Vue->>Vue: 2. mounted() 生命週期
    Vue->>Axios: 3. analyticsApi.getDashboard()

    Note over Axios: 請求攔截器
    Axios->>Axios: 4. 添加 JWT Token<br/>到 Authorization Header

    Axios->>Controller: 5. GET /api/analytics/dashboard

    Note over Controller: JWT 驗證 (Spring Security)
    Controller->>Controller: 6. 驗證 Token 有效性<br/>解析使用者資訊

    Controller->>Service: 7. getDashboardSummary()

    Note over Service: 業務邏輯處理
    Service->>Cache: 8. 檢查快取是否存在

    alt 快取存在
        Cache-->>Service: 9a. 返回快取資料
        Service-->>Controller: 10a. 返回 DashboardDTO
    else 快取不存在
        Cache-->>Service: 9b. 快取不存在
        Service->>Mapper: 10b. getDashboardSummary()
        Mapper->>DB: 11b. 執行 SQL 查詢<br/>聚合統計
        DB-->>Mapper: 12b. 返回查詢結果
        Mapper-->>Service: 13b. 返回 DTO
        Service->>Cache: 14b. 更新快取
        Service-->>Controller: 15b. 返回 DashboardDTO
    end

    Controller-->>Axios: 16. HTTP 200 + JSON 資料

    Note over Axios: 回應攔截器
    Axios->>Axios: 17. 統一錯誤處理<br/>提取 response.data

    Axios-->>Vue: 18. 返回 Dashboard 資料
    Vue->>Vue: 19. 更新 data 狀態
    Vue->>User: 20. 渲染 ECharts 圖表
```

**流程說明**：

1. **使用者操作**：開啟 Dashboard 頁面
2. **前端生命週期**：Vue3 mounted 鉤子觸發
3. **API 呼叫**：透過 Axios 發送 HTTP 請求
4. **請求攔截**：自動添加 JWT Token
5. **後端接收**：Controller 接收請求
6. **JWT 驗證**：Spring Security 驗證 Token
7. **業務處理**：Service 層處理業務邏輯
8. **快取檢查**：優先從快取讀取
9-15. **資料查詢**：快取命中或查詢資料庫
16. **回應返回**：JSON 格式返回
17. **回應攔截**：統一處理錯誤
18-20. **前端渲染**：更新狀態並繪製圖表

---

## Service 模組關係圖

展示 Service 層的內部結構和相互依賴關係。

```mermaid
graph TB
    subgraph "Service 層架構"
        A[AnalyticsService<br/>分析服務]

        A --> B[Dashboard 查詢]
        A --> C[銷售趨勢分析]
        A --> D[產品分析]
        A --> E[客戶分析]
        A --> F[地區分析]
        A --> G[快取管理]

        B --> B1[getDashboardSummary]
        B --> B2[getTodayStatistics]
        B --> B3[getMonthStatistics]

        C --> C1[getYearlySalesTrend]
        C --> C2[getMonthlySalesTrend]
        C --> C3[getDailySalesTrend]

        D --> D1[getProductSalesRanking]
        D --> D2[getSalesByCategory]

        E --> E1[getCustomerPurchaseRanking]
        E --> E2[getSalesByCustomerType]

        F --> F1[getSalesByRegion]
        F --> F2[getRegionSalesRanking]

        G --> G1[updateDashboardCache]
        G --> G2[updateTop10ProductsCache]
        G --> G3[getDashboardFromCache]
        G --> G4[getTop10ProductsFromCache]
    end

    subgraph "依賴的 Mapper"
        M1[AnalyticsMapper]
        M2[CacheMapper]
    end

    subgraph "依賴的工具"
        U1[ObjectMapper<br/>JSON 序列化]
        U2[Logger<br/>日誌記錄]
    end

    B1 --> M1
    B2 --> M1
    B3 --> M1
    C1 --> M1
    C2 --> M1
    C3 --> M1
    D1 --> M1
    D2 --> M1
    E1 --> M1
    E2 --> M1
    F1 --> M1
    F2 --> M1

    G1 --> M1
    G1 --> M2
    G1 --> U1
    G2 --> M1
    G2 --> M2
    G2 --> U1
    G3 --> M2
    G3 --> U1
    G4 --> M2
    G4 --> U1

    A --> U2

    style A fill:#ffeb3b
    style G fill:#4caf50
```

**模組說明**：

- **AnalyticsService**：核心分析服務，提供所有 BI 分析功能
- **Dashboard 查詢**：彙總統計資料
- **銷售趨勢分析**：時間序列分析
- **產品分析**：產品排行和分類統計
- **客戶分析**：客戶價值分析
- **地區分析**：地區銷售對比
- **快取管理**：讀寫快取，提升效能

---

## 快取查詢流程圖

展示快取機制的完整流程，包括快取命中、未命中、更新策略。

```mermaid
graph TD
    A[API 請求進入] --> B{查詢類型判斷}

    B -->|Dashboard 查詢| C[getDashboardSummary]
    B -->|Top10 產品| D[getProductRanking]
    B -->|其他查詢| E[直接查詢資料庫]

    C --> F{檢查快取}
    F -->|快取存在| G[從 analytics_cache 讀取]
    F -->|快取不存在| H[執行 SQL 查詢]

    G --> I[解析 JSON]
    I --> J[返回 DTO]

    H --> K[聚合統計]
    K --> L[返回結果]
    L --> M[不寫入快取<br/>由 Scheduled 更新]

    D --> N{檢查快取}
    N -->|快取存在| O[從 analytics_cache 讀取]
    N -->|快取不存在| P[執行 SQL 查詢]

    O --> Q[解析 JSON]
    Q --> R[返回 List DTO]

    P --> S[JOIN 多表查詢]
    S --> T[返回結果]
    T --> U[不寫入快取<br/>由 Scheduled 更新]

    E --> V[執行 MyBatis 查詢]
    V --> W[返回結果]

    subgraph "Scheduled 定時更新快取"
        X[每 10 分鐘] --> Y[updateDashboardCache]
        Z[每小時] --> AA[updateTop10ProductsCache]
        AB[每日 02:00] --> AC[updateDailyAnalyticsCache]

        Y --> AD[查詢資料庫]
        AA --> AD
        AC --> AD

        AD --> AE[序列化為 JSON]
        AE --> AF[UPSERT 到 analytics_cache]
    end

    style F fill:#fff59d
    style N fill:#fff59d
    style AF fill:#4caf50
```

**快取策略說明**：

1. **查詢流程**：
   - Dashboard 和 Top10 查詢優先檢查快取
   - 快取命中：直接返回，響應速度 < 10ms
   - 快取未命中：查詢資料庫，響應速度 100-500ms

2. **更新策略**：
   - 採用**定時主動更新**，而非被動寫入
   - Dashboard：每 10 分鐘更新（高頻查詢）
   - Top10 產品：每小時更新（中頻查詢）
   - 每日分析：凌晨 02:00 更新（低頻查詢）

3. **優勢**：
   - 避免快取穿透
   - 查詢效能穩定
   - 資料庫負載可控

---

## Scheduled 排程流程圖

展示三個定時任務的執行時間、執行內容、相依關係。

```mermaid
gantt
    title BI 平台定時任務排程表
    dateFormat HH:mm
    axisFormat %H:%M

    section Dashboard 快取
    每 10 分鐘更新 Dashboard :active, task1, 00:00, 10m
    每 10 分鐘更新 Dashboard :active, task2, 00:10, 10m
    每 10 分鐘更新 Dashboard :active, task3, 00:20, 10m
    每 10 分鐘更新 Dashboard :active, task4, 00:30, 10m
    每 10 分鐘更新 Dashboard :active, task5, 00:40, 10m
    每 10 分鐘更新 Dashboard :active, task6, 00:50, 10m

    section Top10 產品快取
    每小時更新 Top10 :crit, task7, 00:00, 1m
    每小時更新 Top10 :crit, task8, 01:00, 1m
    每小時更新 Top10 :crit, task9, 02:00, 1m

    section 每日分析快取
    每日凌晨 02:00 更新 :milestone, task10, 02:00, 5m
```

**排程執行流程**：

```mermaid
graph TB
    A[AnalyticsCacheScheduler<br/>排程調度器] --> B[updateDashboardCache<br/>每 10 分鐘]
    A --> C[updateTop10ProductsCache<br/>每小時]
    A --> D[updateDailyAnalyticsCache<br/>每日 02:00]

    B --> B1[查詢 Dashboard 摘要]
    B1 --> B2[查詢今日統計]
    B2 --> B3[查詢本月統計]
    B3 --> B4[合併資料]
    B4 --> B5[序列化為 JSON]
    B5 --> B6[UPSERT 到快取表]
    B6 --> B7[記錄日誌]

    C --> C1[查詢 Top 10 產品]
    C1 --> C2[JOIN 多表查詢]
    C2 --> C3[計算銷售金額]
    C3 --> C4[排序取前 10]
    C4 --> C5[序列化為 JSON]
    C5 --> C6[UPSERT 到快取表]
    C6 --> C7[記錄日誌]

    D --> D1[更新 Dashboard 快取]
    D1 --> D2[更新 Top10 產品快取]
    D2 --> D3[清理過期快取<br/>expired_at < NOW]
    D3 --> D4[記錄日誌]

    style A fill:#ff9800
    style B fill:#4caf50
    style C fill:#2196f3
    style D fill:#9c27b0
```

**排程設計理由**：

1. **Dashboard 每 10 分鐘**：
   - 使用者最常查看的頁面
   - 需要較新鮮的資料
   - 10 分鐘延遲可接受

2. **Top10 產品每小時**：
   - 產品排行變化較慢
   - 每小時更新足夠
   - 減少資料庫負載

3. **每日分析凌晨 02:00**：
   - 業務低峰期，資料庫負載低
   - 當日資料已完整
   - 為早上使用者提供最新資料

---

## 資料流向圖

展示資料從產生到展示的完整流向。

```mermaid
graph LR
    subgraph "資料產生層"
        A[業務系統] --> B[(orders 訂單)]
        A --> C[(order_items 明細)]
        A --> D[(customers 客戶)]
        A --> E[(products 產品)]
    end

    subgraph "資料處理層"
        F[Scheduled 定時任務]
        G[MyBatis Mapper]

        F --> F1[每 10 分鐘<br/>Dashboard]
        F --> F2[每小時<br/>Top10]
        F --> F3[每日<br/>全量分析]

        F1 --> G
        F2 --> G
        F3 --> G
    end

    subgraph "資料存儲層"
        H[(analytics_cache<br/>快取表)]
    end

    subgraph "資料查詢層"
        I[AnalyticsService]
        I --> I1{快取命中?}
        I1 -->|是| I2[讀取快取]
        I1 -->|否| I3[查詢資料庫]
    end

    subgraph "資料展示層"
        J[Controller]
        K[Vue3 元件]
        L[ECharts 圖表]
    end

    B --> G
    C --> G
    D --> G
    E --> G

    G --> H

    H --> I2
    B --> I3
    C --> I3
    D --> I3
    E --> I3

    I2 --> J
    I3 --> J

    J -->|REST API| K
    K --> L

    style B fill:#e3f2fd
    style C fill:#e3f2fd
    style D fill:#e3f2fd
    style E fill:#e3f2fd
    style H fill:#fff9c4
    style L fill:#f3e5f5
```

**資料流向說明**：

1. **資料產生**：業務系統產生訂單、客戶、產品資料
2. **資料處理**：Scheduled 定時任務執行聚合運算
3. **資料存儲**：運算結果存入 analytics_cache
4. **資料查詢**：Service 層優先讀取快取，未命中則查詢原始資料
5. **資料展示**：Controller 返回 JSON，Vue3 渲染 ECharts 圖表

---

## JWT 認證流程圖

展示 JWT Token 的產生、驗證、刷新流程（未來擴展功能）。

```mermaid
sequenceDiagram
    participant User as 使用者
    participant Frontend as Vue3 前端
    participant AuthController as 認證 Controller
    participant UserService as 使用者服務
    participant DB as users 表
    participant JwtUtil as JWT 工具類
    participant SecurityFilter as Security Filter
    participant ApiController as 業務 Controller

    Note over User,DB: 登入流程
    User->>Frontend: 1. 輸入帳號密碼
    Frontend->>AuthController: 2. POST /api/auth/login<br/>{username, password}
    AuthController->>UserService: 3. 驗證使用者
    UserService->>DB: 4. SELECT * FROM users<br/>WHERE username = ?
    DB-->>UserService: 5. 返回使用者資料
    UserService->>UserService: 6. BCrypt 驗證密碼

    alt 密碼正確
        UserService-->>AuthController: 7. 驗證成功
        AuthController->>JwtUtil: 8. 產生 JWT Token
        JwtUtil-->>AuthController: 9. 返回 Token
        AuthController-->>Frontend: 10. {token, userInfo}
        Frontend->>Frontend: 11. 儲存到 localStorage
        Frontend-->>User: 12. 登入成功，跳轉 Dashboard
    else 密碼錯誤
        UserService-->>AuthController: 7. 驗證失敗
        AuthController-->>Frontend: 10. HTTP 401 Unauthorized
        Frontend-->>User: 12. 顯示錯誤訊息
    end

    Note over User,ApiController: API 請求流程
    User->>Frontend: 13. 點擊查看產品分析
    Frontend->>Frontend: 14. 從 localStorage 讀取 Token
    Frontend->>ApiController: 15. GET /api/analytics/products<br/>Header: Authorization: Bearer {token}

    ApiController->>SecurityFilter: 16. 攔截請求
    SecurityFilter->>JwtUtil: 17. 驗證 Token

    alt Token 有效
        JwtUtil-->>SecurityFilter: 18. Token 有效，解析使用者資訊
        SecurityFilter->>SecurityFilter: 19. 設定 SecurityContext
        SecurityFilter-->>ApiController: 20. 放行請求
        ApiController->>ApiController: 21. 執行業務邏輯
        ApiController-->>Frontend: 22. 返回資料
        Frontend-->>User: 23. 顯示產品分析
    else Token 無效/過期
        JwtUtil-->>SecurityFilter: 18. Token 無效
        SecurityFilter-->>Frontend: 20. HTTP 401 Unauthorized
        Frontend->>Frontend: 21. 清除 localStorage
        Frontend-->>User: 22. 跳轉登入頁
    end
```

**JWT 認證說明**（未來擴展）：

1. **登入流程**：
   - 使用者輸入帳號密碼
   - 後端驗證並產生 JWT Token
   - 前端儲存 Token 到 localStorage

2. **API 請求流程**：
   - 前端自動添加 Token 到 Header
   - Security Filter 驗證 Token
   - Token 有效則放行，無效則返回 401

3. **Token 結構**：
   - Header：演算法資訊
   - Payload：使用者資訊（userId, username, role）
   - Signature：簽名驗證

---

## 圖表使用說明

以上所有圖表使用 Mermaid 語法編寫，可在以下平台查看：

- **GitHub**：直接渲染 Mermaid 圖表
- **VS Code**：安裝 Mermaid 外掛預覽
- **線上工具**：https://mermaid.live/

圖表將隨系統演進持續更新。
