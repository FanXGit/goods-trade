CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    sku VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    price DECIMAL(19, 2) NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_merchant_sku (merchant_id, sku)
);

CREATE TABLE IF NOT EXISTS inventories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    sku VARCHAR(64) NOT NULL,
    quantity INT NOT NULL,
    version INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_merchant_sku (merchant_id, sku)
);
