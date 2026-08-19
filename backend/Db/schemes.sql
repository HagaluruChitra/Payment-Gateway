CREATE TABLE merchants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    business_name VARCHAR(100) NOT NULL,
    contact_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE api_keys (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    merchant_id BIGINT NOT NULL,

    public_key VARCHAR(100) NOT NULL UNIQUE,

    secret_key VARCHAR(100) NOT NULL UNIQUE,

    environment ENUM('PRODUCTION', 'TEST')
        DEFAULT 'TEST',

    status ENUM('ACTIVE', 'REVOKED')
        DEFAULT 'ACTIVE',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (merchant_id)
        REFERENCES merchants(id)
        ON DELETE CASCADE
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    merchant_id BIGINT NOT NULL,

    payment_reference VARCHAR(50) NOT NULL UNIQUE,

    order_id VARCHAR(100) NOT NULL,

    amount DECIMAL(12,2) NOT NULL,

    currency VARCHAR(10) DEFAULT 'INR',

    status ENUM(
        'CREATED',
        'PENDING',
        'PROCESSING',
        'SUCCESS',
        'FAILED',
        'CANCELLED',
        'EXPIRED'
    ) DEFAULT 'CREATED',

    description VARCHAR(255),

    customer_name VARCHAR(100),

    customer_email VARCHAR(100),

    customer_phone VARCHAR(15),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (merchant_id)
        REFERENCES merchants(id)
);

CREATE TABLE payment_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    payment_id BIGINT NOT NULL,

    transaction_reference VARCHAR(50) NOT NULL UNIQUE,

    payment_method ENUM(
        'UPI',
        'CREDIT_CARD',
        'DEBIT_CARD',
        'NET_BANKING',
        'WALLET',
        'EMI'
    ) NOT NULL,

    provider VARCHAR(50),

    status ENUM(
        'INITIATED',
        'PROCESSING',
        'SUCCESS',
        'FAILED'
    ) DEFAULT 'INITIATED',

    gateway_transaction_id VARCHAR(100),

    failure_reason VARCHAR(255),

    processed_at TIMESTAMP NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (payment_id)
        REFERENCES payments(id)
        ON DELETE CASCADE
);

CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    payment_id BIGINT NOT NULL,

    refund_reference VARCHAR(50) NOT NULL UNIQUE,

    amount DECIMAL(12,2) NOT NULL,

    reason VARCHAR(255),

    status ENUM(
        'PENDING',
        'PROCESSING',
        'SUCCESS',
        'FAILED'
    ) DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (payment_id)
        REFERENCES payments(id)
        ON DELETE CASCADE
);

CREATE TABLE webhooks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    payment_id BIGINT NOT NULL,

    merchant_id BIGINT NOT NULL,

    event_type VARCHAR(50) NOT NULL,

    payload JSON,

    status ENUM(
        'PENDING',
        'SENT',
        'FAILED'
    ) DEFAULT 'PENDING',

    sent_at TIMESTAMP NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (payment_id)
        REFERENCES payments(id),

    FOREIGN KEY (merchant_id)
        REFERENCES merchants(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    merchant_id BIGINT,

    payment_id BIGINT,

    action VARCHAR(100) NOT NULL,

    description TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (merchant_id)
        REFERENCES merchants(id),

    FOREIGN KEY (payment_id)
        REFERENCES payments(id)
);