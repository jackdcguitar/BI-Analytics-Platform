# ============================================================
# 企業資料分析 BI 平台 - 前端 Dockerfile
# 基於 Node.js + Nginx
# ============================================================

# 第一階段：建置
FROM node:18-alpine AS builder

# 設定工作目錄
WORKDIR /app

# 複製 package.json 和 package-lock.json
COPY package*.json ./

# 安裝依賴
RUN npm ci --only=production

# 複製原始碼
COPY . .

# 建置專案
RUN npm run build

# 第二階段：執行
FROM nginx:alpine

# 複製建置產物到 Nginx
COPY --from=builder /app/dist /usr/share/nginx/html

# 複製 Nginx 配置（如果有自訂配置）
# COPY nginx.conf /etc/nginx/nginx.conf

# 暴露埠號
EXPOSE 80

# 啟動 Nginx
CMD ["nginx", "-g", "daemon off;"]
