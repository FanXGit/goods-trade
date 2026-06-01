-- =============================================================================
-- Goods Trade 商品交易系统 — 数据库初始化脚本（汇总版）
-- =============================================================================
-- 数据库：goodstrade
-- 字符集：utf8mb4
-- 说明：
--   1. 汇总各微服务 Flyway 迁移脚本，便于本地手工建库或 DBA 审阅
--   2. 各服务运行时仍使用各自 db/migration 下的 Flyway 脚本（独立 flyway_*_history 表）
--   3. 执行前请先创建数据库：CREATE DATABASE goodstrade DEFAULT CHARSET utf8mb4;
-- =============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------------------------------
-- 用户域 (user-service)
-- -----------------------------------------------------------------------------

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username    VARCHAR(64)  NOT NULL                COMMENT '用户名，全局唯一',
    created_at  DATETIME     NOT NULL                COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='用户表';

-- -----------------------------------------------------------------------------
-- 商家域 (merchant-service)
-- -----------------------------------------------------------------------------

-- 商家表
CREATE TABLE IF NOT EXISTS merchants (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商家主键',
    name        VARCHAR(128)  NOT NULL                COMMENT '商家名称',
    created_at  DATETIME      NOT NULL                COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='商家表';

-- -----------------------------------------------------------------------------
-- 商品目录 + 库存域 (catalog-inventory-service，单进程双 BC)
-- -----------------------------------------------------------------------------

-- 商品/SKU 表（创建后价格不可修改）
CREATE TABLE IF NOT EXISTS products (
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '商品主键',
    merchant_id BIGINT         NOT NULL                COMMENT '所属商家 ID',
    sku         VARCHAR(64)    NOT NULL                COMMENT '商品 SKU 编码，商家内唯一',
    name        VARCHAR(128)   NOT NULL                COMMENT '商品名称',
    price       DECIMAL(19, 2) NOT NULL                COMMENT '单价（CNY），创建后不可变',
    created_at  DATETIME       NOT NULL                COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_sku (merchant_id, sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='商品 SKU 表';

-- 库存表
CREATE TABLE IF NOT EXISTS inventories (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '库存主键',
    merchant_id BIGINT       NOT NULL                COMMENT '所属商家 ID',
    sku         VARCHAR(64)  NOT NULL                COMMENT '商品 SKU',
    quantity    INT          NOT NULL                COMMENT '当前库存数量',
    version     INT          NOT NULL DEFAULT 0      COMMENT '乐观锁版本号',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_sku (merchant_id, sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='库存表';

-- -----------------------------------------------------------------------------
-- 账户域 (account-service)
-- -----------------------------------------------------------------------------

-- 用户预存账户表
CREATE TABLE IF NOT EXISTS user_accounts (
    id       BIGINT         NOT NULL AUTO_INCREMENT COMMENT '账户主键',
    user_id  BIGINT         NOT NULL                COMMENT '用户 ID',
    balance  DECIMAL(19, 2) NOT NULL DEFAULT 0      COMMENT '账户余额（CNY）',
    version  INT            NOT NULL DEFAULT 0      COMMENT '乐观锁版本号',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='用户预存现金账户表';

-- 商家现金账户表
CREATE TABLE IF NOT EXISTS merchant_accounts (
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '账户主键',
    merchant_id BIGINT         NOT NULL                COMMENT '商家 ID',
    balance     DECIMAL(19, 2) NOT NULL DEFAULT 0      COMMENT '账户余额（CNY）',
    version     INT            NOT NULL DEFAULT 0      COMMENT '乐观锁版本号',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_id (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='商家现金账户表';

-- 账户流水表
-- type 枚举：DEPOSIT-充值, DEBIT-用户扣款, CREDIT-商家入账, REFUND-用户退款, MERCHANT_REFUND-商家扣回
-- account_type 枚举：USER, MERCHANT
CREATE TABLE IF NOT EXISTS account_transactions (
    id               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '流水主键',
    account_type     VARCHAR(16)    NOT NULL                COMMENT '账户类型：USER / MERCHANT',
    account_owner_id BIGINT         NOT NULL                COMMENT '账户主体 ID（用户 ID 或商家 ID）',
    merchant_id      BIGINT         NULL                    COMMENT '关联商家 ID（扣款/退款场景）',
    order_id         BIGINT         NULL                    COMMENT '关联订单 ID',
    type             VARCHAR(32)    NOT NULL                COMMENT '流水类型：DEPOSIT/DEBIT/CREDIT/REFUND/MERCHANT_REFUND',
    amount           DECIMAL(19, 2) NOT NULL                COMMENT '交易金额（CNY）',
    created_at       DATETIME       NOT NULL                COMMENT '流水创建时间',
    PRIMARY KEY (id),
    INDEX idx_merchant_created (merchant_id, created_at),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='账户交易流水表';

-- -----------------------------------------------------------------------------
-- 订单域 (order-service)
-- -----------------------------------------------------------------------------

-- 订单表
-- status 枚举：PENDING_PAYMENT-待支付, PAID-已支付, CANCELLED-已取消, REFUNDED-已退款
CREATE TABLE IF NOT EXISTS orders (
    id              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单主键',
    user_id         BIGINT         NOT NULL                COMMENT '下单用户 ID',
    merchant_id     BIGINT         NOT NULL                COMMENT '商家 ID',
    sku             VARCHAR(64)    NOT NULL                COMMENT '商品 SKU',
    quantity        INT            NOT NULL                COMMENT '购买数量',
    unit_price      DECIMAL(19, 2) NOT NULL                COMMENT '下单时单价快照（CNY）',
    total_amount    DECIMAL(19, 2) NOT NULL                COMMENT '订单总金额（CNY）',
    status          VARCHAR(32)    NOT NULL                COMMENT '订单状态：PENDING_PAYMENT/PAID/CANCELLED/REFUNDED',
    idempotency_key VARCHAR(64)    NULL                    COMMENT '幂等键，防重复下单',
    created_at      DATETIME       NOT NULL                COMMENT '创建时间',
    updated_at      DATETIME       NOT NULL                COMMENT '最后更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_idempotency (idempotency_key),
    INDEX idx_user (user_id),
    INDEX idx_merchant_updated (merchant_id, updated_at, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='订单表';

-- -----------------------------------------------------------------------------
-- 结算域 (settlement-service)
-- -----------------------------------------------------------------------------

-- 日结报告表
CREATE TABLE IF NOT EXISTS settlement_reports (
    id                BIGINT         NOT NULL AUTO_INCREMENT COMMENT '报告主键',
    merchant_id       BIGINT         NOT NULL                COMMENT '商家 ID',
    settlement_date   DATE           NOT NULL                COMMENT '结算自然日',
    sold_amount       DECIMAL(19, 2) NOT NULL                COMMENT '当日已售金额（已支付订单合计）',
    user_debit_amount DECIMAL(19, 2) NOT NULL                COMMENT '当日用户账户扣款金额合计',
    matched           TINYINT(1)     NOT NULL                COMMENT '是否对账一致：1-是，0-否',
    created_at        DATETIME       NOT NULL                COMMENT '报告生成时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant_date (merchant_id, settlement_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='商家日结报告表';

-- 结算差异表（对账不一致时记录）
CREATE TABLE IF NOT EXISTS settlement_discrepancies (
    id                BIGINT         NOT NULL AUTO_INCREMENT COMMENT '差异记录主键',
    report_id         BIGINT         NOT NULL                COMMENT '关联结算报告 ID',
    merchant_id       BIGINT         NOT NULL                COMMENT '商家 ID',
    sold_amount       DECIMAL(19, 2) NOT NULL                COMMENT '当日已售金额',
    user_debit_amount DECIMAL(19, 2) NOT NULL                COMMENT '当日用户扣款金额',
    diff_amount       DECIMAL(19, 2) NOT NULL                COMMENT '差异金额（sold - debit）',
    reason            VARCHAR(512)   NOT NULL                COMMENT '差异原因说明',
    created_at        DATETIME       NOT NULL                COMMENT '记录创建时间',
    PRIMARY KEY (id),
    INDEX idx_merchant (merchant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='结算差异表';

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- 表清单速查
-- =============================================================================
-- | 表名                      | 所属服务                  | 说明           |
-- |---------------------------|---------------------------|----------------|
-- | users                     | user-service              | 用户           |
-- | merchants                 | merchant-service          | 商家           |
-- | products                  | catalog-inventory-service | 商品 SKU       |
-- | inventories               | catalog-inventory-service | 库存           |
-- | user_accounts             | account-service           | 用户预存账户   |
-- | merchant_accounts         | account-service           | 商家账户       |
-- | account_transactions      | account-service           | 账户流水       |
-- | orders                    | order-service             | 订单           |
-- | settlement_reports        | settlement-service        | 日结报告       |
-- | settlement_discrepancies  | settlement-service        | 结算差异       |
-- =============================================================================
