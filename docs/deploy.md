# 部署指南 - Rocky Linux 9.6

本文件說明如何在 Rocky Linux 9.6 上部署企業資料分析 BI 平台。

## 目錄

- [環境準備](#環境準備)
- [安裝 Docker](#安裝-docker)
- [部署步驟](#部署步驟)
- [服務管理](#服務管理)
- [故障排除](#故障排除)

## 環境準備

### 系統需求

- **作業系統**：Rocky Linux 9.6
- **記憶體**：最少 4GB RAM（建議 8GB+）
- **硬碟**：最少 20GB 可用空間
- **CPU**：2 核心以上

### 更新系統

```bash
# 更新系統套件
sudo dnf update -y

# 安裝基本工具
sudo dnf install -y wget curl vim git
```

## 安裝 Docker

### 1. 移除舊版本（如果有）

```bash
sudo dnf remove docker \
                docker-client \
                docker-client-latest \
                docker-common \
                docker-latest \
                docker-latest-logrotate \
                docker-logrotate \
                docker-engine
```

### 2. 安裝 Docker

```bash
# 安裝 dnf-plugins-core
sudo dnf install -y dnf-plugins-core

# 添加 Docker 官方倉庫
sudo dnf config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo

# 安裝 Docker Engine
sudo dnf install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# 啟動 Docker 服務
sudo systemctl start docker
sudo systemctl enable docker

# 驗證安裝
sudo docker --version
sudo docker compose version
```

### 3. 配置 Docker（可選）

```bash
# 將當前使用者加入 docker 群組（避免每次使用 sudo）
sudo usermod -aG docker $USER

# 重新登入以生效
# 或執行：
newgrp docker
```

## 部署步驟

### 1. 下載專案

```bash
# 進入部署目錄
cd /opt

# 複製專案（假設已經上傳到伺服器）
# 方法一：從 Git 倉庫
git clone https://github.com/your-repo/BI-Analytics-Platform.git

# 方法二：從本地上傳
# scp -r BI-Analytics-Platform user@server:/opt/

# 進入專案目錄
cd BI-Analytics-Platform
```

### 2. 配置環境變數

```bash
# 複製環境變數範例檔案
cp .env.example .env

# 編輯環境變數
vim .env
```

`.env` 檔案內容：
```env
# MySQL 配置
MYSQL_ROOT_PASSWORD=YourSecurePassword123

# Spring Profile
SPRING_PROFILES_ACTIVE=prod

# API URL
VUE_APP_API_BASE_URL=http://your-server-ip:8080/api
```

### 3. 建立資料目錄（可選）

```bash
# 建立資料持久化目錄
sudo mkdir -p /data/bi-platform/mysql
sudo chmod -R 755 /data/bi-platform
```

### 4. 啟動服務

```bash
# 啟動所有服務
docker compose up -d

# 查看服務狀態
docker compose ps

# 查看日誌
docker compose logs -f
```

### 5. 驗證部署

```bash
# 檢查 MySQL 是否啟動
docker compose logs mysql

# 檢查後端是否啟動
docker compose logs backend

# 檢查前端是否啟動
docker compose logs frontend

# 測試 API
curl http://localhost:8080/api/analytics/dashboard
```

## 服務管理

### 查看服務狀態

```bash
# 查看所有容器狀態
docker compose ps

# 查看資源使用情況
docker stats
```

### 查看日誌

```bash
# 查看所有服務日誌
docker compose logs

# 查看特定服務日誌
docker compose logs backend
docker compose logs frontend
docker compose logs mysql

# 即時查看日誌
docker compose logs -f backend
```

### 重啟服務

```bash
# 重啟所有服務
docker compose restart

# 重啟特定服務
docker compose restart backend
docker compose restart frontend
```

### 停止服務

```bash
# 停止所有服務
docker compose stop

# 停止並移除容器
docker compose down

# 停止並移除容器和資料（危險！）
docker compose down -v
```

### 更新版本

```bash
# 拉取最新程式碼
git pull origin main

# 重新建置並啟動
docker compose up -d --build

# 查看更新後的服務
docker compose ps
```

## 防火牆配置

```bash
# 開放必要的埠號
sudo firewall-cmd --permanent --add-port=80/tcp       # 前端
sudo firewall-cmd --permanent --add-port=8080/tcp     # 後端 API
sudo firewall-cmd --permanent --add-port=3306/tcp     # MySQL（如需外部存取）

# 重新載入防火牆
sudo firewall-cmd --reload

# 查看開放的埠號
sudo firewall-cmd --list-ports
```

## 效能優化

### Docker 配置優化

編輯 `/etc/docker/daemon.json`：

```json
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  },
  "storage-driver": "overlay2"
}
```

重啟 Docker：
```bash
sudo systemctl restart docker
```

### 資料庫優化

編輯 MySQL 配置（在 docker-compose.yml 中添加）：

```yaml
services:
  mysql:
    command:
      - --max_connections=200
      - --innodb_buffer_pool_size=1G
      - --query_cache_size=0
```

## 備份與還原

### 備份資料庫

```bash
# 備份資料庫
docker compose exec mysql mysqldump -uroot -p bi_platform > backup_$(date +%Y%m%d).sql

# 備份到指定目錄
docker compose exec mysql mysqldump -uroot -p bi_platform > /backup/bi_platform_$(date +%Y%m%d).sql
```

### 還原資料庫

```bash
# 還原資料庫
docker compose exec -T mysql mysql -uroot -p bi_platform < backup_20241117.sql
```

### 備份 Docker Volume

```bash
# 備份 MySQL 資料
docker run --rm \
  -v bi-analytics-platform_mysql_data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/mysql_data_backup.tar.gz -C /data .
```

## 故障排除

### 問題 1：容器無法啟動

```bash
# 查看詳細日誌
docker compose logs -f [service_name]

# 檢查容器狀態
docker compose ps

# 檢查資源使用
docker stats
```

### 問題 2：資料庫連線失敗

```bash
# 檢查 MySQL 容器是否啟動
docker compose ps mysql

# 進入 MySQL 容器測試連線
docker compose exec mysql mysql -uroot -p

# 檢查網路連接
docker compose exec backend ping mysql
```

### 問題 3：前端無法存取後端 API

```bash
# 檢查後端是否正常運行
curl http://localhost:8080/api/analytics/dashboard

# 檢查 CORS 配置
# 編輯 backend/src/main/java/com/enterprise/bi/config/WebConfig.java
```

### 問題 4：埠號衝突

```bash
# 查看埠號佔用
sudo netstat -tuln | grep -E '80|8080|3306'

# 修改 docker-compose.yml 中的埠號映射
# 例如：將 "80:80" 改為 "8081:80"
```

## 監控與日誌

### 設定日誌輪替

編輯 `/etc/logrotate.d/bi-platform`：

```
/opt/BI-Analytics-Platform/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    notifempty
    create 0644 root root
    sharedscripts
}
```

### 系統監控

```bash
# 即時監控容器資源
watch -n 1 docker stats

# 監控磁碟使用
df -h

# 監控記憶體使用
free -h
```

## 生產環境建議

1. **使用 HTTPS**：配置 Nginx 反向代理和 SSL 憑證
2. **資料庫密碼**：使用強密碼並定期更換
3. **定期備份**：設定 cron 定時備份資料庫
4. **監控告警**：整合 Prometheus + Grafana 監控
5. **日誌管理**：使用 ELK 或其他日誌收集系統
6. **限制訪問**：配置防火牆規則，限制外部訪問
7. **定期更新**：保持系統和依賴套件為最新版本

## 自動化部署腳本

建立部署腳本 `deploy.sh`：

```bash
#!/bin/bash

# 停止舊版本
docker compose down

# 拉取最新程式碼
git pull origin main

# 重新建置並啟動
docker compose up -d --build

# 等待服務啟動
sleep 10

# 檢查服務狀態
docker compose ps

# 顯示日誌
docker compose logs -f
```

執行部署：
```bash
chmod +x deploy.sh
./deploy.sh
```

## 聯絡支援

如有問題，請聯絡：
- Email: support@example.com
- GitHub Issues: https://github.com/your-repo/BI-Analytics-Platform/issues
