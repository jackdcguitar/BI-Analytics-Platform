package com.enterprise.bi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置類別
 * 配置 Spring MVC 相關設定
 *
 * 功能：
 * - CORS 跨域配置
 * - 攔截器配置
 * - 靜態資源配置
 *
 * @author Enterprise BI Team
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 配置 CORS 跨域請求
     *
     * 說明：
     * - 允許前端（Vue）從不同 port 呼叫 API
     * - 開發環境：允許 localhost:8080, localhost:3000 等
     * - 生產環境：應限制為實際的前端網域
     *
     * 安全建議：
     * - 生產環境不要使用 allowedOrigins("*")
     * - 明確指定允許的來源網域
     * - 限制允許的 HTTP 方法
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*") // 允許所有來源（開發用，生產環境應改為具體網域）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // 預檢請求快取時間（秒）
    }
}
