# 企業資料分析 BI 平台

完整的企業級商業智慧分析系統，基於 **Spring Boot + MyBatis + MySQL + Vue3 + ECharts** 開發。

## 快速連結

- **完整文件**：[docs/README.md](docs/README.md)
- **資料庫設計**：[docs/db_mysql.md](docs/db_mysql.md)
- **API 文件**：[docs/api.md](docs/api.md)
- **部署指南**：[docs/deploy.md](docs/deploy.md)

## 一鍵啟動

```bash
# 複製環境變數
cp .env.example .env

# 啟動所有服務
docker-compose up -d

# 訪問系統
# 前端：http://localhost
# 後端：http://localhost:8080/api
```

## 專案特色

- ✅ 企業級分層架構
- ✅ 完整中文註釋
- ✅ MyBatis 原生 SQL 優化
- ✅ Scheduled 定時快取
- ✅ ECharts 專業圖表
- ✅ Docker 一鍵部署

## 目錄結構

```
BI-Analytics-Platform/
├── backend/         # Spring Boot 後端
├── frontend/        # Vue3 前端
├── database/        # 資料庫腳本
├── docs/            # 完整文件
└── docker-compose.yml
```

## 技術棧

**後端**：Spring Boot 3.2 + MyBatis + MySQL 8.0
**前端**：Vue3 + ECharts 5.4 + Element Plus
**部署**：Docker + Docker Compose

## 詳細文件

請查閱 [docs/README.md](docs/README.md) 獲取完整說明。

---

**Enterprise BI Team** | MIT License
