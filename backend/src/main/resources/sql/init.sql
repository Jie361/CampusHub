CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(32) UNIQUE,
    nickname VARCHAR(50) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(255),
    college VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    credit_score INT NOT NULL DEFAULT 100,
    privacy_settings TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS task (
    task_id INT PRIMARY KEY AUTO_INCREMENT,
    publisher_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    category VARCHAR(30) NOT NULL,
    tags VARCHAR(255),
    location VARCHAR(100),
    expected_time DATETIME,
    reward VARCHAR(100),
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_publisher FOREIGN KEY (publisher_id) REFERENCES users(user_id),
    INDEX idx_task_category_status (category, status),
    INDEX idx_task_publisher (publisher_id)
);

CREATE TABLE IF NOT EXISTS task_order (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    task_id INT NOT NULL,
    requester_id INT NOT NULL,
    provider_id INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACCEPTED',
    accepted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    confirm_deadline DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_task FOREIGN KEY (task_id) REFERENCES task(task_id),
    CONSTRAINT fk_order_requester FOREIGN KEY (requester_id) REFERENCES users(user_id),
    CONSTRAINT fk_order_provider FOREIGN KEY (provider_id) REFERENCES users(user_id),
    INDEX idx_order_task (task_id),
    INDEX idx_order_provider (provider_id),
    INDEX idx_order_requester (requester_id),
    INDEX idx_order_status (status)
);

CREATE TABLE IF NOT EXISTS review (
    review_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    reviewer_id INT NOT NULL,
    target_user_id INT NOT NULL,
    rating TINYINT NOT NULL,
    comment TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES task_order(order_id),
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(user_id),
    CONSTRAINT fk_review_target FOREIGN KEY (target_user_id) REFERENCES users(user_id),
    UNIQUE KEY uk_order_reviewer (order_id, reviewer_id),
    INDEX idx_review_target (target_user_id)
);

CREATE TABLE IF NOT EXISTS notification (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type VARCHAR(30) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    related_id INT,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_notification_user_read (user_id, is_read)
);
