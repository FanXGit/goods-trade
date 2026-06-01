CREATE TABLE IF NOT EXISTS settlement_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id BIGINT NOT NULL,
    settlement_date DATE NOT NULL,
    sold_amount DECIMAL(19, 2) NOT NULL,
    user_debit_amount DECIMAL(19, 2) NOT NULL,
    matched TINYINT(1) NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY uk_merchant_date (merchant_id, settlement_date)
);

CREATE TABLE IF NOT EXISTS settlement_discrepancies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    merchant_id BIGINT NOT NULL,
    sold_amount DECIMAL(19, 2) NOT NULL,
    user_debit_amount DECIMAL(19, 2) NOT NULL,
    diff_amount DECIMAL(19, 2) NOT NULL,
    reason VARCHAR(512) NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_merchant (merchant_id)
);
