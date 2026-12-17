-- ============================================================
-- Ticket System Plus 数据库初始化脚本
-- 表结构根据实体类整理，如与你本地数据库不一致，请以本地为准
-- ============================================================
CREATE DATABASE IF NOT EXISTS ticket_system DEFAULT CHARACTER SET utf8mb4;
USE ticket_system;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 演出活动表
CREATE TABLE IF NOT EXISTS event (
    id    BIGINT PRIMARY KEY AUTO_INCREMENT,
    name  VARCHAR(128)   NOT NULL,
    venue VARCHAR(128)   NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

-- 票档库存表（一个活动可有多个票档，如 VIP / 普通）
CREATE TABLE IF NOT EXISTS ticket_inventory (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id        BIGINT         NOT NULL,
    ticket_type     VARCHAR(32)    NOT NULL,
    price           DECIMAL(10, 2) NOT NULL,
    total_stock     INT            NOT NULL,
    available_stock INT            NOT NULL,
    INDEX idx_event_id (event_id)
);

-- 订单表
CREATE TABLE IF NOT EXISTS ticket_order (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no     VARCHAR(64)    NOT NULL UNIQUE,
    user_id      BIGINT         NOT NULL,
    inventory_id BIGINT         NOT NULL,
    quantity     INT            NOT NULL,
    unit_price   DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status       VARCHAR(16)    NOT NULL DEFAULT 'PENDING',
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status_created_at (status, created_at)
);

-- 示例数据
INSERT INTO t_user (username, password_hash) VALUES ('test', 'not-a-real-hash');
INSERT INTO event (name, venue, price) VALUES ('周杰伦演唱会', '上海体育场', 680.00);
INSERT INTO ticket_inventory (event_id, ticket_type, price, total_stock, available_stock)
VALUES (1, 'VIP', 1280.00, 100, 100),
       (1, '普通', 680.00, 500, 500);
