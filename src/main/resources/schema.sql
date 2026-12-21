CREATE DATABASE IF NOT EXISTS reconciliation_db;
USE reconciliation_db;

CREATE TABLE IF NOT EXISTS runs (
    run_id VARCHAR(64) PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    total_bank_trades INT DEFAULT 0,
    total_clearing_trades INT DEFAULT 0,
    matched_count INT DEFAULT 0,
    total_breaks INT DEFAULT 0,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS breaks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    run_id VARCHAR(64) NOT NULL,
    trade_id VARCHAR(64) NOT NULL,
    break_type VARCHAR(30) NOT NULL,
    bank_price DECIMAL(15,2) NULL,
    clearing_price DECIMAL(15,2) NULL,
    bank_quantity INT NULL,
    clearing_quantity INT NULL,
    detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_run_trade (run_id, trade_id),
    CONSTRAINT fk_run FOREIGN KEY (run_id) REFERENCES runs(run_id)
) ENGINE=InnoDB;