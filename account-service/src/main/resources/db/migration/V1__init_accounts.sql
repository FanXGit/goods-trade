CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_user_id (user_id)
);

CREATE TABLE IF NOT EXISTS merchant_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0,
    version INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_merchant_id (merchant_id)
);

CREATE TABLE IF NOT EXISTS account_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_type VARCHAR(16) NOT NULL,
    account_owner_id BIGINT NOT NULL,
    merchant_id BIGINT NULL,
    order_id BIGINT NULL,
    type VARCHAR(32) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_merchant_created (merchant_id, created_at),
    INDEX idx_type (type)
);
