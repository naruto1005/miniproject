-- ===========================================
-- DATABASE AND TABLE CREATION FOR REVIEW SYSTEM
-- ===========================================

-- 1. Create Database
CREATE DATABASE IF NOT EXISTS review_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE review_system;

-- ===========================================
-- 2. Users Table
-- Stores all registered users
-- ===========================================
CREATE TABLE users (
user_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
name VARCHAR(150) NOT NULL,
email VARCHAR(255) NOT NULL UNIQUE,
password_hash VARCHAR(255) NOT NULL,
email_verified TINYINT(1) NOT NULL DEFAULT 0,
government_id_verified TINYINT(1) NOT NULL DEFAULT 0,
date_registered DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
is_active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===========================================
-- 3. Email Verification Tokens Table
-- Stores tokens for verifying user emails
-- ===========================================
CREATE TABLE email_verification_tokens (
id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
user_id BIGINT UNSIGNED NOT NULL,
token_hash VARCHAR(255) NOT NULL,
expires_at DATETIME NOT NULL,
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===========================================
-- 4. Password Reset Tokens Table
-- Stores tokens for resetting passwords
-- ===========================================
CREATE TABLE password_reset_tokens (
id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
user_id BIGINT UNSIGNED NOT NULL,
token_hash VARCHAR(255) NOT NULL,
expires_at DATETIME NOT NULL,
used_flag TINYINT(1) NOT NULL DEFAULT 0,
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===========================================
-- 5. Refresh Tokens Table
-- Stores refresh tokens for JWT authentication
-- ===========================================
CREATE TABLE refresh_tokens (
id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
user_id BIGINT UNSIGNED NOT NULL,
token_hash VARCHAR(255) NOT NULL,
issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
expires_at DATETIME NOT NULL,
revoked_flag TINYINT(1) NOT NULL DEFAULT 0,
ip_address VARCHAR(45) NULL,
user_agent VARCHAR(255) NULL,
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===========================================
-- 6. Government ID Verification Table
-- Stores status and proof URL for verification
-- ===========================================
CREATE TABLE government_id_verifications (
id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
user_id BIGINT UNSIGNED NOT NULL,
status ENUM('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
proof_url VARCHAR(1024) NULL,
verified_on DATETIME NULL,
created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

