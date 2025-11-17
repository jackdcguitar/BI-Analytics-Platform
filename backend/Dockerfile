# ============================================================
# 企業資料分析 BI 平台 - 後端 Dockerfile
# 基於 OpenJDK 17 + Spring Boot
# ============================================================

# 第一階段：建置
FROM maven:3.9-eclipse-temurin-17 AS builder

# 設定工作目錄
WORKDIR /app

# 複製 Maven 配置檔案
COPY pom.xml .

# 下載依賴（利用 Docker 快取）
RUN mvn dependency:go-offline -B

# 複製原始碼
COPY src ./src

# 建置應用程式（跳過測試）
RUN mvn clean package -DskipTests

# 第二階段：執行
FROM eclipse-temurin:17-jre

# 設定工作目錄
WORKDIR /app

# 從建置階段複製 JAR 檔案
COPY --from=builder /app/target/*.jar app.jar

# 暴露埠號
EXPOSE 8080

# 健康檢查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 啟動應用程式
ENTRYPOINT ["java", "-jar", "-Xms512m", "-Xmx1024m", "app.jar"]
