package com.enterprise.bi.mapper;

import com.enterprise.bi.entity.AnalyticsCache;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 快取 Mapper 介面
 * 用於分析快取資料的 CRUD 操作
 *
 * 功能：
 * - 儲存/更新快取
 * - 查詢快取
 * - 刪除過期快取
 *
 * @author Enterprise BI Team
 */
@Mapper
public interface CacheMapper {

    /**
     * 根據指標名稱和鍵值查詢快取
     *
     * @param metricName 指標名稱
     * @param metricKey 指標鍵值
     * @return 快取資料
     */
    AnalyticsCache findByMetricNameAndKey(@Param("metricName") String metricName,
                                           @Param("metricKey") String metricKey);

    /**
     * 新增快取
     *
     * @param cache 快取物件
     * @return 影響行數
     */
    int insert(AnalyticsCache cache);

    /**
     * 更新快取
     *
     * @param cache 快取物件
     * @return 影響行數
     */
    int update(AnalyticsCache cache);

    /**
     * 儲存或更新快取
     * 如果已存在則更新，否則新增
     *
     * @param cache 快取物件
     * @return 影響行數
     */
    int upsert(AnalyticsCache cache);

    /**
     * 刪除過期的快取
     *
     * @return 刪除筆數
     */
    int deleteExpired();

    /**
     * 刪除指定指標的快取
     *
     * @param metricName 指標名稱
     * @return 刪除筆數
     */
    int deleteByMetricName(@Param("metricName") String metricName);
}
