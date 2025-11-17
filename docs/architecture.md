# 系統架構文件

## 系統概述

企業資料分析 BI 平台採用**前後端分離**架構，基於 **Spring Boot + MyBatis + MySQL + Vue3 + ECharts** 技術棧，實現完整的商業智慧分析功能。

## 系統架構圖

詳見 [diagrams.md](diagrams.md#系統架構圖)

## 架構設計理念

### 1. 分層架構（Layered Architecture）

```
┌─────────────────────────────────────┐
│  Presentation Layer (展示層)         │
│  Vue3 + ECharts + Element Plus       │
└─────────────────────────────────────┘
              ↓ REST API
┌─────────────────────────────────────┐
│  Controller Layer (控制層)           │
│  Spring MVC @RestController          │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│  Service Layer (業務邏輯層)          │
│  AnalyticsService + CacheService     │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│  Data Access Layer (資料存取層)      │
│  MyBatis Mapper (XML + Interface)    │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│  Data Layer (資料層)                 │
│  MySQL 8.0                          │
└─────────────────────────────────────┘
```

**優勢**：
- **職責清晰**：每層專注於自己的職責
- **易於測試**：可單獨測試每一層
- **易於維護**：修改某一層不影響其他層
- **可擴展**：可在任意層增加功能

### 2. 模組劃分

#### 後端模組

```
com.enterprise.bi
├── controller/        # REST API 控制器
│   └── AnalyticsController.java (11 個 API)
│
├── service/           # 業務邏輯層
│   └── AnalyticsService.java (分析邏輯 + 快取管理)
│
├── mapper/            # 資料存取層
│   ├── AnalyticsMapper.java (分析查詢)
│   ├── CacheMapper.java (快取操作)
│   └── UserMapper.java (使用者管理)
│
├── entity/            # 實體類別
│   ├── Product.java
│   ├── Customer.java
│   ├── Order.java
│   └── AnalyticsCache.java
│
├── dto/               # 資料傳輸物件
│   ├── DashboardDTO.java
│   ├── SalesTrendDTO.java
│   └── ProductAnalysisDTO.java
│
├── scheduled/         # 定時任務
│   └── AnalyticsCacheScheduler.java
│
├── config/            # 配置類別
│   ├── MyBatisConfig.java
│   ├── WebConfig.java
│   └── SchedulingConfig.java
│
└── exception/         # 異常處理
    └── GlobalExceptionHandler.java
```

#### 前端模組

```
frontend/src
├── views/             # 頁面元件
│   ├── Dashboard.vue (儀表板)
│   ├── ProductAnalysis.vue (產品分析)
│   └── CustomerAnalysis.vue (客戶分析)
│
├── components/        # 通用元件
│   ├── ChartCard.vue (圖表卡片)
│   └── FilterPanel.vue (篩選面板)
│
├── api/               # API 服務
│   └── analytics.js (封裝所有 API 呼叫)
│
└── router/            # 路由配置
    └── index.js
```

## 資料流向

詳見 [diagrams.md](diagrams.md#資料流向圖)

**流程說明**：
1. 使用者操作 Vue3 元件
2. 呼叫 Axios API 服務
3. Controller 接收 HTTP 請求
4. Service 層檢查快取
5. 若快取命中，直接返回
6. 若快取未命中，Mapper 查詢資料庫
7. 返回 JSON 資料
8. 前端 ECharts 繪製圖表

## 快取架構

### 快取層次

```
┌─────────────────────────────────────┐
│  L1: Service 層記憶體快取 (未來)      │
│  Caffeine / Guava Cache             │
└─────────────────────────────────────┘
              ↓ Miss
┌─────────────────────────────────────┐
│  L2: MySQL analytics_cache 表       │
│  定時任務預運算                       │
└─────────────────────────────────────┘
              ↓ Miss
┌─────────────────────────────────────┐
│  L3: 原始資料表查詢                   │
│  orders, order_items, products...   │
└─────────────────────────────────────┘
```

### 快取更新流程

詳見 [diagrams.md](diagrams.md#快取查詢流程圖)

## 定時任務架構

### Scheduled 任務調度

```
AnalyticsCacheScheduler
├── updateDashboardCache()        @Scheduled(cron = "0 0/10 * * * *")
├── updateTop10ProductsCache()    @Scheduled(cron = "0 0 * * * *")
└── updateDailyAnalyticsCache()   @Scheduled(cron = "0 0 2 * * *")
```

### 任務相依性

```
updateDailyAnalyticsCache (02:00)
├── 1. updateDashboardCache()
├── 2. updateTop10ProductsCache()
└── 3. deleteExpiredCache()
```

## 安全架構（未來擴展）

### JWT 認證流程

詳見 [diagrams.md](diagrams.md#jwt-認證流程圖)

### 權限控制

```
ADMIN (管理員)
├── 所有功能
└── 系統配置

MANAGER (經理)
├── 查看所有分析
└── 匯出報表

USER (一般使用者)
└── 查看 Dashboard
```

## 部署架構

### Docker 容器化部署

```
┌─────────────────────────────────────┐
│  Nginx Container (Port 80)          │
│  ├── 靜態檔案服務 (Vue3)              │
│  └── 反向代理 → Backend              │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│  Backend Container (Port 8080)      │
│  Spring Boot Application            │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│  MySQL Container (Port 3306)        │
│  ├── bi_platform Database           │
│  └── Volume 持久化                   │
└─────────────────────────────────────┘
```

### 網路架構

```
bi-network (Docker Network)
├── frontend (nginx:alpine)
├── backend (openjdk:17)
└── mysql (mysql:8.0)
```

## 擴展方案

### 水平擴展

**應用層擴展**：
```
Load Balancer (Nginx)
├── Backend Instance 1
├── Backend Instance 2
└── Backend Instance 3
```

**資料層擴展**：
```
MySQL Master (寫入)
├── MySQL Slave 1 (讀取)
├── MySQL Slave 2 (讀取)
└── MySQL Slave 3 (讀取)
```

### 未來技術引入

| 技術 | 用途 | 引入時機 |
|------|------|----------|
| Redis | 熱點資料快取 | QPS > 10000 |
| Elasticsearch | 全文檢索、日誌 | 資料量 > 1000萬 |
| Kafka | 訊息佇列、事件驅動 | 需即時資料流 |
| Kubernetes | 容器編排 | 需自動擴展 |

## 監控與日誌

### 應用監控（Spring Boot Actuator）

```
/actuator/health          # 健康檢查
/actuator/metrics         # 系統指標
/actuator/info            # 應用資訊
```

### 日誌架構

```
Application Logs (Logback)
├── Console Output (開發環境)
└── File Output (生產環境)
    ├── bi-platform.log (所有日誌)
    └── bi-platform-error.log (錯誤日誌)
```

## 總結

本系統架構遵循以下設計原則：
- **簡單實用**：避免過度設計
- **易於維護**：清晰的分層和模組劃分
- **可擴展**：預留擴展空間
- **高效能**：合理使用快取和索引

