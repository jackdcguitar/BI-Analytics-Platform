# 企業資料分析 BI 平台（Business Intelligence Platform）

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.3-green.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)

## 系統簡介

**企業資料分析 BI 平台**是一套完整的企業級商業智慧分析系統，專為中小型企業設計，提供全面的銷售數據分析與視覺化功能。

本系統整合了現代化的技術棧，包括 **Spring Boot**、**MyBatis**、**MySQL**、**Vue3** 和 **ECharts**，實現了從資料儲存、業務邏輯處理到前端圖表展示的完整閉環。系統採用前後端分離架構，支援 Docker 容器化部署，適合企業快速導入使用。

### 核心功能

本系統提供以下核心分析功能：

- **Dashboard 儀表板**：即時顯示關鍵業務指標（總營收、訂單數、平均客單價、客戶數）
- **銷售趨勢分析**：支援年度、月度、每日三種時間粒度的銷售趨勢分析
- **產品分析**：產品銷售排行、分類銷售統計、Top10 熱銷產品
- **客戶分析**：客戶購買排行、客戶類型分析（VIP、一般、企業客戶）
- **地區分析**：地區銷售統計、地區排行
- **快取機制**：透過 Scheduled 定時任務預運算分析結果，大幅提升查詢效能

### 技術特色

- ✅ **企業級架構**：採用分層架構（Controller、Service、Mapper），易於維護和擴展
- ✅ **高效能查詢**：使用 MyBatis 原生 SQL，針對 BI 查詢場景優化
- ✅ **智慧快取**：定時預運算常用指標，減少資料庫負載
- ✅ **完整中文註釋**：所有程式碼含詳細中文註釋，適合初學者學習
- ✅ **容器化部署**：提供完整的 Docker 配置，一鍵啟動
- ✅ **專業圖表**：使用 ECharts 實現專業級資料視覺化

## 技術棧

### 後端技術

| 技術 | 版本 | 用途 | 為何使用 |
|------|------|------|----------|
| **Spring Boot** | 3.2.0 | 後端核心框架 | 企業標準、生態完善、開發效率高 |
| **Spring MVC** | - | REST API | 清晰的 MVC 架構、易於測試 |
| **MyBatis** | 3.0.3 | ORM 框架 | SQL 可控、效率高、適合複雜查詢 |
| **MySQL** | 8.0 | 關聯式資料庫 | 成熟穩定、支援複雜統計查詢 |
| **HikariCP** | - | 連接池 | 高效能的資料庫連接池 |
| **Jackson** | - | JSON 處理 | JSON 序列化/反序列化 |
| **SLF4J + Logback** | - | 日誌框架 | 標準的日誌記錄方案 |

### 前端技術

| 技術 | 版本 | 用途 | 為何使用 |
|------|------|------|----------|
| **Vue3** | 3.3 | 前端框架 | 語法簡單、生態完善 |
| **Vue Router** | 4.2 | 路由管理 | SPA 頁面導航 |
| **ECharts** | 5.4 | 圖表庫 | 專業圖表、企業常用 |
| **Axios** | 1.6 | HTTP 客戶端 | API 呼叫、攔截器功能 |
| **Element Plus** | 2.4 | UI 元件庫 | 豐富的 UI 元件 |

### 部署技術

| 技術 | 用途 |
|------|------|
| **Docker** | 容器化應用程式 |
| **Docker Compose** | 多容器編排 |
| **Nginx** | 前端靜態檔案伺服器 |

## 快速開始

### 前置需求

- Java 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.6+
- Docker & Docker Compose（可選）

### 方法一：使用 Docker（推薦）

1. **複製專案**
   ```bash
   git clone https://github.com/your-repo/BI-Analytics-Platform.git
   cd BI-Analytics-Platform
   ```

2. **配置環境變數**
   ```bash
   cp .env.example .env
   # 編輯 .env 檔案，設定資料庫密碼等
   ```

3. **啟動所有服務**
   ```bash
   docker-compose up -d
   ```

4. **訪問系統**
   - 前端：http://localhost
   - 後端 API：http://localhost:8080/api
   - MySQL：localhost:3306

### 方法二：本地開發

#### 後端啟動

1. **建立資料庫**
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/init-data.sql
   ```

2. **修改配置**
   ```bash
   cd backend
   # 編輯 src/main/resources/application.yml
   # 修改資料庫連線資訊
   ```

3. **啟動後端**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

#### 前端啟動

1. **安裝依賴**
   ```bash
   cd frontend
   npm install
   ```

2. **啟動開發伺服器**
   ```bash
   npm run serve
   ```

3. **訪問**
   - 前端：http://localhost:8080

## 專案結構

```
BI-Analytics-Platform/
├── backend/                 # 後端 Spring Boot 專案
│   ├── src/main/java/
│   │   └── com/enterprise/bi/
│   │       ├── controller/  # REST API 控制器
│   │       ├── service/     # 業務邏輯層
│   │       ├── mapper/      # MyBatis Mapper 介面
│   │       ├── entity/      # 實體類別
│   │       ├── dto/         # 資料傳輸物件
│   │       ├── config/      # 配置類別
│   │       ├── exception/   # 異常處理
│   │       └── scheduled/   # 定時任務
│   ├── src/main/resources/
│   │   ├── mapper/          # MyBatis XML 檔案
│   │   └── application.yml  # 應用程式配置
│   ├── pom.xml              # Maven 配置
│   └── Dockerfile           # Docker 配置
│
├── frontend/                # 前端 Vue3 專案
│   ├── src/
│   │   ├── views/           # 頁面元件
│   │   ├── components/      # 通用元件
│   │   ├── api/             # API 服務
│   │   └── router/          # 路由配置
│   ├── package.json         # NPM 配置
│   └── Dockerfile           # Docker 配置
│
├── database/                # 資料庫腳本
│   ├── schema.sql           # 資料表結構
│   └── init-data.sql        # 初始資料
│
├── docs/                    # 文件
│   ├── README.md            # 專案說明
│   ├── architecture.md      # 系統架構
│   ├── db_mysql.md          # 資料庫設計
│   ├── api.md               # API 文件
│   ├── analytics_logic.md   # 分析邏輯
│   └── deploy.md            # 部署指南
│
├── docker-compose.yml       # Docker Compose 配置
└── .env.example             # 環境變數範例
```

## 核心功能說明

### 1. Dashboard 儀表板

提供企業關鍵指標的即時監控：

- 總營收、總訂單數、平均訂單金額、總客戶數
- 今日/本月銷售統計
- 月度銷售趨勢折線圖
- Top 10 熱銷產品長條圖

### 2. 銷售趨勢分析

支援三種時間粒度的銷售趨勢分析：

- **年度趨勢**：觀察長期業務增長
- **月度趨勢**：分析季節性變化
- **每日趨勢**：掌握短期波動

### 3. 產品分析

深入分析產品銷售表現：

- 產品銷售排行（Top N）
- 按分類統計銷售
- 產品銷售數量、金額、訂單數

### 4. 快取機制

為提升查詢效能，系統實作了智慧快取機制：

- **Dashboard 指標**：每 10 分鐘更新
- **Top10 產品**：每小時更新
- **每日分析**：每日凌晨 02:00 更新

## 資料庫設計

系統使用 MySQL 8.0，共 8 張資料表：

| 資料表 | 用途 | 重要索引 |
|--------|------|----------|
| `regions` | 地區資料 | region_code |
| `categories` | 產品分類 | category_code |
| `products` | 產品資料 | product_code, category_id |
| `customers` | 客戶資料 | customer_code, region_id |
| `orders` | 訂單主表 | order_date, customer_id |
| `order_items` | 訂單明細 | order_id, product_id |
| `analytics_cache` | 分析快取 | metric_name, metric_key |
| `users` | 系統使用者 | username |

詳細設計請參閱：[資料庫設計文件](db_mysql.md)

## API 文件

### Dashboard API

```http
GET /api/analytics/dashboard
```

回應範例：
```json
{
  "totalRevenue": 5280000,
  "totalOrders": 210,
  "avgOrderValue": 25142.86,
  "totalCustomers": 100
}
```

### 銷售趨勢 API

```http
GET /api/analytics/sales/trend?granularity=monthly&startDate=2024-01-01&endDate=2024-12-31
```

詳細 API 文件請參閱：[API 文件](api.md)

## 部署指南

### Rocky Linux 9.6 部署

詳細的部署步驟請參閱：[部署文件](deploy.md)

包含：
- Docker 安裝
- 環境配置
- 服務啟動
- 日誌查看
- 版本更新

## 效能優化

本系統針對 BI 查詢場景進行了多項優化：

1. **資料庫索引**：在關鍵欄位建立索引（order_date, product_id, customer_id）
2. **查詢快取**：透過 Scheduled 任務預運算常用指標
3. **連接池**：使用 HikariCP 優化資料庫連線
4. **SQL 優化**：避免 N+1 查詢，使用適當的 JOIN

## 安全性

- ✅ 參數驗證
- ✅ SQL 注入防護（MyBatis PreparedStatement）
- ✅ CORS 跨域配置
- ✅ 全域異常處理
- ✅ 日誌記錄

## 貢獻指南

歡迎提交 Issue 和 Pull Request！

## 授權

本專案採用 MIT 授權。詳見 [LICENSE](../LICENSE) 檔案。

## 作者

Enterprise BI Team

## 聯絡方式

- Email: contact@example.com
- GitHub: https://github.com/your-repo/BI-Analytics-Platform

---

**適合場景**：
- 企業內部使用
- 面試作品展示
- 學習 Spring Boot + MyBatis + Vue3
- 快速建立 BI 系統原型
