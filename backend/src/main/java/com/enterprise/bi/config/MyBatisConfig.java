package com.enterprise.bi.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置類別
 * 配置 MyBatis 相關設定
 *
 * 功能：
 * - Mapper 掃描配置
 * - 分頁外掛配置（可選）
 * - 類型處理器配置（可選）
 *
 * @author Enterprise BI Team
 */
@Configuration
@MapperScan("com.enterprise.bi.mapper") // 掃描 Mapper 介面
public class MyBatisConfig {
    // MyBatis 基本配置在 application.yml 中設定
    // 這裡可以添加額外的配置，例如分頁外掛、攔截器等
}
