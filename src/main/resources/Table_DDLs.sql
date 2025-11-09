create database users;

use users;

CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) UNIQUE NOT NULL,
    phone_number VARCHAR(20),
    gender ENUM('MALE', 'FEMALE', 'OTHER'),
    date_of_birth DATE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by VARCHAR(100)
);

CREATE TABLE user_profiles (
    profile_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    bio TEXT,
    occupation VARCHAR(100),
    nationality VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE addresses (
    address_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    address_type ENUM('HOME','WORK','OTHER'),
    street VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    is_primary BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE user_export_batches (
    batch_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_batch_id BIGINT NULL,
    batch_name VARCHAR(255),
    folder_name VARCHAR(255),
    batch_size INT,
    start_user_id BIGINT,
    end_user_id BIGINT,
    total_users INT,
    status ENUM('IN_PROGRESS', 'COMPLETED', 'FAILED'),
    blob_path VARCHAR(500),
    blob_url VARCHAR(500),
    started_at DATETIME,
    completed_at DATETIME,
    error_message TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    CONSTRAINT fk_parent_batch FOREIGN KEY (parent_batch_id) REFERENCES user_export_batches(batch_id)
);

ALTER TABLE user_export_batches ADD COLUMN folder_name VARCHAR(255);

CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_phone ON users(phone_number);

CREATE INDEX idx_user_profile_user ON user_profiles(user_id);
CREATE INDEX idx_address_user ON addresses(user_id);

CREATE INDEX idx_user_profile_occupation ON user_profiles(occupation);
CREATE INDEX idx_address_user_primary ON addresses(user_id, is_primary);

CREATE INDEX idx_parent_batch ON user_export_batches(parent_batch_id);
CREATE INDEX idx_batch_status ON user_export_batches(status);
CREATE INDEX idx_batch_folder ON user_export_batches(folder_name);
