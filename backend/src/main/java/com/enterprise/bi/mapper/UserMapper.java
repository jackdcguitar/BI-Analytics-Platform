package com.enterprise.bi.mapper;

import com.enterprise.bi.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 使用者 Mapper 介面
 * 用於使用者相關的資料庫操作
 *
 * 功能：
 * - 使用者查詢
 * - 登入驗證
 * - 更新登入時間
 *
 * @author Enterprise BI Team
 */
@Mapper
public interface UserMapper {

    /**
     * 根據使用者名稱查詢使用者
     * 用於登入驗證
     *
     * @param username 使用者名稱
     * @return 使用者物件
     */
    User findByUsername(@Param("username") String username);

    /**
     * 根據 ID 查詢使用者
     *
     * @param id 使用者 ID
     * @return 使用者物件
     */
    User findById(@Param("id") Long id);

    /**
     * 更新最後登入時間
     *
     * @param userId 使用者 ID
     * @return 影響行數
     */
    int updateLastLoginTime(@Param("userId") Long userId);
}
