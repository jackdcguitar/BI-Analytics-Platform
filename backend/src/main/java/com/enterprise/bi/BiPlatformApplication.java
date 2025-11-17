package com.enterprise.bi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BI 平台主程式入口
 *
 * 系統名稱：企業資料分析 BI 平台
 * 版本：1.0.0
 * 技術棧：Spring Boot + MyBatis + MySQL + Vue3 + ECharts
 *
 * 功能模組：
 * - Dashboard 儀表板
 * - 銷售趨勢分析
 * - 產品分析
 * - 客戶分析
 * - 地區分析
 *
 * @author Enterprise BI Team
 */
@SpringBootApplication
public class BiPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(BiPlatformApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  企業資料分析 BI 平台啟動成功！");
        System.out.println("  API 位址：http://localhost:8080/api");
        System.out.println("========================================\n");
    }
}
