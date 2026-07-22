-- ==========================================================
-- V1: Initial schema for Agri Inventory Management System
-- ==========================================================

CREATE TABLE admin (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL DEFAULT 'ADMIN',
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE app_user (
    id              BIGSERIAL PRIMARY KEY,
    whatsapp_number VARCHAR(20)  NOT NULL UNIQUE,
    name            VARCHAR(150),
    city            VARCHAR(150),
    village         VARCHAR(150),
    language        VARCHAR(10)  NOT NULL DEFAULT 'en',
    created_at      TIMESTAMP NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE product (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    category    VARCHAR(100),
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT uq_product_name UNIQUE (name)
);

CREATE TABLE inventory (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES app_user (id),
    product_id  BIGINT NOT NULL REFERENCES product (id),
    quantity    NUMERIC(12, 2) NOT NULL,
    unit        VARCHAR(20) NOT NULL DEFAULT 'KG',
    city        VARCHAR(150),
    village     VARCHAR(150),
    latitude    DOUBLE PRECISION,
    longitude   DOUBLE PRECISION,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE conversation_history (
    id              BIGSERIAL PRIMARY KEY,
    whatsapp_number VARCHAR(20) NOT NULL,
    message         TEXT,
    response        TEXT,
    created_at      TIMESTAMP NOT NULL DEFAULT now()
);

-- Indexes for common lookups/filters
CREATE INDEX idx_inventory_user_id     ON inventory (user_id);
CREATE INDEX idx_inventory_product_id  ON inventory (product_id);
CREATE INDEX idx_inventory_city        ON inventory (city);
CREATE INDEX idx_inventory_created_at  ON inventory (created_at);
CREATE INDEX idx_user_city             ON app_user (city);
CREATE INDEX idx_conv_history_number   ON conversation_history (whatsapp_number);
