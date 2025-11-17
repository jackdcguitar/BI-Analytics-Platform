-- ============================================================
-- 企業資料分析 BI 平台 - 資料庫結構設計
-- Database: MySQL 8.0+
-- Charset: utf8mb4
-- Collation: utf8mb4_unicode_ci
-- ============================================================

-- 建立資料庫
CREATE DATABASE IF NOT EXISTS bi_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bi_platform;

-- ============================================================
-- 1. 地區資料表 (regions)
-- 用途：儲存銷售地區資訊，用於地區分析
-- 關聯：被 customers 表外鍵引用
-- ============================================================
CREATE TABLE regions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '地區唯一識別碼',
    region_name VARCHAR(100) NOT NULL COMMENT '地區名稱（例如：台北、台中、高雄）',
    region_code VARCHAR(20) NOT NULL COMMENT '地區代碼',
    parent_id BIGINT DEFAULT NULL COMMENT '上層地區ID（支援階層式地區結構）',
    level INT DEFAULT 1 COMMENT '地區層級（1:國家, 2:縣市, 3:區域）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_region_code (region_code) COMMENT '地區代碼索引，加速按代碼查詢',
    INDEX idx_parent_id (parent_id) COMMENT '上層地區索引，用於階層查詢',
    UNIQUE KEY uk_region_code (region_code) COMMENT '地區代碼唯一約束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地區資料表';

-- ============================================================
-- 2. 產品分類表 (categories)
-- 用途：儲存產品分類資訊
-- 關聯：被 products 表外鍵引用
-- ============================================================
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分類唯一識別碼',
    category_name VARCHAR(100) NOT NULL COMMENT '分類名稱（例如：電子產品、服飾、食品）',
    category_code VARCHAR(50) NOT NULL COMMENT '分類代碼',
    description TEXT COMMENT '分類描述',
    parent_id BIGINT DEFAULT NULL COMMENT '上層分類ID（支援多層分類）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_parent_id (parent_id) COMMENT '上層分類索引',
    UNIQUE KEY uk_category_code (category_code) COMMENT '分類代碼唯一約束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='產品分類表';

-- ============================================================
-- 3. 產品資料表 (products)
-- 用途：儲存產品基本資訊
-- 關聯：被 order_items 表外鍵引用，關聯 categories 表
-- 查詢場景：產品分析、銷售排行、庫存查詢
-- ============================================================
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '產品唯一識別碼',
    product_name VARCHAR(200) NOT NULL COMMENT '產品名稱',
    product_code VARCHAR(50) NOT NULL COMMENT '產品編號',
    category_id BIGINT NOT NULL COMMENT '產品分類ID（外鍵關聯 categories）',
    price DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '產品單價（元）',
    cost DECIMAL(12, 2) DEFAULT 0.00 COMMENT '產品成本（元）',
    stock_quantity INT DEFAULT 0 COMMENT '庫存數量',
    description TEXT COMMENT '產品描述',
    status TINYINT DEFAULT 1 COMMENT '狀態（1:上架, 0:下架）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_category_id (category_id) COMMENT '分類索引，用於按分類查詢產品',
    INDEX idx_product_code (product_code) COMMENT '產品編號索引',
    INDEX idx_status (status) COMMENT '狀態索引，用於查詢上架產品',
    UNIQUE KEY uk_product_code (product_code) COMMENT '產品編號唯一約束',
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT COMMENT '外鍵約束：產品分類'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='產品資料表';

-- ============================================================
-- 4. 客戶資料表 (customers)
-- 用途：儲存客戶基本資訊
-- 關聯：被 orders 表外鍵引用，關聯 regions 表
-- 查詢場景：客戶分析、地區分析、客戶排行
-- ============================================================
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '客戶唯一識別碼',
    customer_name VARCHAR(100) NOT NULL COMMENT '客戶姓名',
    customer_code VARCHAR(50) NOT NULL COMMENT '客戶編號',
    email VARCHAR(100) COMMENT '電子郵件',
    phone VARCHAR(20) COMMENT '聯絡電話',
    region_id BIGINT NOT NULL COMMENT '所屬地區ID（外鍵關聯 regions）',
    customer_type VARCHAR(20) DEFAULT 'GENERAL' COMMENT '客戶類型（VIP, GENERAL, ENTERPRISE）',
    credit_limit DECIMAL(12, 2) DEFAULT 0.00 COMMENT '信用額度',
    status TINYINT DEFAULT 1 COMMENT '狀態（1:啟用, 0:停用）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_region_id (region_id) COMMENT '地區索引，用於地區分析',
    INDEX idx_customer_code (customer_code) COMMENT '客戶編號索引',
    INDEX idx_customer_type (customer_type) COMMENT '客戶類型索引',
    UNIQUE KEY uk_customer_code (customer_code) COMMENT '客戶編號唯一約束',
    FOREIGN KEY (region_id) REFERENCES regions(id) ON DELETE RESTRICT COMMENT '外鍵約束：所屬地區'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客戶資料表';

-- ============================================================
-- 5. 訂單主表 (orders)
-- 用途：儲存訂單主要資訊
-- 關聯：關聯 customers 表，被 order_items 表外鍵引用
-- 查詢場景：銷售趨勢分析、客戶分析、時間序列分析
-- ============================================================
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '訂單唯一識別碼',
    order_no VARCHAR(50) NOT NULL COMMENT '訂單編號',
    customer_id BIGINT NOT NULL COMMENT '客戶ID（外鍵關聯 customers）',
    order_date DATE NOT NULL COMMENT '訂單日期（重要：用於時間序列分析）',
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '訂單總金額（元）',
    discount_amount DECIMAL(12, 2) DEFAULT 0.00 COMMENT '折扣金額（元）',
    final_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '實付金額（元）',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '訂單狀態（PENDING, CONFIRMED, SHIPPED, COMPLETED, CANCELLED）',
    payment_method VARCHAR(20) COMMENT '付款方式（CASH, CREDIT_CARD, BANK_TRANSFER）',
    remark TEXT COMMENT '備註',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_order_no (order_no) COMMENT '訂單編號索引',
    INDEX idx_customer_id (customer_id) COMMENT '客戶索引，用於客戶分析',
    INDEX idx_order_date (order_date) COMMENT '訂單日期索引（重要：時間序列分析的核心索引）',
    INDEX idx_status (status) COMMENT '訂單狀態索引',
    INDEX idx_order_date_status (order_date, status) COMMENT '複合索引：日期+狀態，加速篩選查詢',
    UNIQUE KEY uk_order_no (order_no) COMMENT '訂單編號唯一約束',
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT COMMENT '外鍵約束：客戶'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單主表';

-- ============================================================
-- 6. 訂單明細表 (order_items)
-- 用途：儲存訂單產品明細
-- 關聯：關聯 orders 和 products 表
-- 查詢場景：產品銷售分析、產品排行、交叉銷售分析
-- ============================================================
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '訂單明細唯一識別碼',
    order_id BIGINT NOT NULL COMMENT '訂單ID（外鍵關聯 orders）',
    product_id BIGINT NOT NULL COMMENT '產品ID（外鍵關聯 products）',
    quantity INT NOT NULL DEFAULT 1 COMMENT '購買數量',
    unit_price DECIMAL(12, 2) NOT NULL COMMENT '單價（下單時的產品單價）',
    discount_rate DECIMAL(5, 2) DEFAULT 0.00 COMMENT '折扣率（%）',
    subtotal DECIMAL(12, 2) NOT NULL COMMENT '小計金額（單價 × 數量）',
    final_price DECIMAL(12, 2) NOT NULL COMMENT '折扣後金額',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_order_id (order_id) COMMENT '訂單索引，用於查詢訂單明細',
    INDEX idx_product_id (product_id) COMMENT '產品索引（重要：產品銷售分析的核心索引）',
    INDEX idx_order_product (order_id, product_id) COMMENT '複合索引：訂單+產品',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE COMMENT '外鍵約束：訂單（刪除訂單時級聯刪除明細）',
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT COMMENT '外鍵約束：產品'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='訂單明細表';

-- ============================================================
-- 7. 分析快取表 (analytics_cache)
-- 用途：儲存預運算的分析結果，減少重複查詢
-- 更新機制：透過 Scheduled 定時任務更新
-- 查詢場景：Dashboard 即時顯示、快速查詢歷史分析結果
-- ============================================================
CREATE TABLE analytics_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '快取唯一識別碼',
    metric_name VARCHAR(100) NOT NULL COMMENT '指標名稱（例如：daily_sales, top10_products, monthly_revenue）',
    metric_key VARCHAR(200) COMMENT '指標鍵值（例如：日期、地區代碼等，用於區分不同維度的同一指標）',
    metric_value TEXT NOT NULL COMMENT '指標值（JSON格式儲存複雜資料結構）',
    metric_type VARCHAR(50) DEFAULT 'JSON' COMMENT '資料類型（JSON, STRING, NUMBER）',
    dimension VARCHAR(50) COMMENT '分析維度（daily, monthly, yearly, region, product, customer）',
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '生成時間（用於判斷快取是否過期）',
    expired_at TIMESTAMP NULL COMMENT '過期時間（NULL表示不過期）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_metric_name (metric_name) COMMENT '指標名稱索引（重要：快取查詢的主要索引）',
    INDEX idx_metric_key (metric_key) COMMENT '指標鍵值索引',
    INDEX idx_metric_name_key (metric_name, metric_key) COMMENT '複合索引：名稱+鍵值',
    INDEX idx_dimension (dimension) COMMENT '維度索引',
    INDEX idx_generated_at (generated_at) COMMENT '生成時間索引，用於清理過期快取',
    UNIQUE KEY uk_metric_cache (metric_name, metric_key) COMMENT '唯一約束：確保同一指標+鍵值只有一筆快取'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分析快取表';

-- ============================================================
-- 8. 使用者表 (users) - 用於登入驗證
-- 用途：儲存系統使用者資訊，支援 JWT 驗證
-- ============================================================
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '使用者唯一識別碼',
    username VARCHAR(50) NOT NULL COMMENT '使用者帳號',
    password VARCHAR(255) NOT NULL COMMENT '密碼（BCrypt 加密）',
    full_name VARCHAR(100) COMMENT '使用者全名',
    email VARCHAR(100) COMMENT '電子郵件',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色（ADMIN, MANAGER, USER）',
    status TINYINT DEFAULT 1 COMMENT '狀態（1:啟用, 0:停用）',
    last_login_at TIMESTAMP NULL COMMENT '最後登入時間',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
    INDEX idx_username (username) COMMENT '使用者名稱索引',
    INDEX idx_role (role) COMMENT '角色索引',
    UNIQUE KEY uk_username (username) COMMENT '使用者名稱唯一約束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='使用者表';

-- ============================================================
-- 索引策略說明
-- ============================================================
-- 1. 主鍵索引（PRIMARY KEY）：所有表都使用 BIGINT AUTO_INCREMENT
-- 2. 唯一索引（UNIQUE KEY）：業務唯一欄位（編號、代碼等）
-- 3. 外鍵索引（FOREIGN KEY INDEX）：自動建立，提升 JOIN 效能
-- 4. 查詢索引（INDEX）：根據查詢場景建立
--    - orders.order_date：時間序列分析的核心
--    - order_items.product_id：產品銷售分析的核心
--    - customers.region_id：地區分析的核心
--    - analytics_cache.metric_name：快取查詢的核心
-- 5. 複合索引：高頻查詢的多欄位組合

-- ============================================================
-- 建立完成
-- ============================================================
