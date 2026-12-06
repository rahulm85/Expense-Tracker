CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;
CREATE TABLE IF NOT EXISTS users (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 email VARCHAR(254) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS transactions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT,
 description VARCHAR(100) NOT NULL,
 amount DECIMAL(10,2) NOT NULL,
 type VARCHAR(10) NOT NULL,
 transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 user_id BIGINT NOT NULL,
 CONSTRAINT chk_transaction_type CHECK(type IN ('INCOME','EXPENSE')),
 CONSTRAINT chk_transaction_amount CHECK(amount>0),
 CONSTRAINT fk_transaction_user FOREIGN KEY(user_id) REFERENCES users(id)
);
CREATE INDEX idx_transactions_user_date ON transactions(user_id,transaction_date);