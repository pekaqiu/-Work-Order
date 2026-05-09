CREATE DATABASE IF NOT EXISTS workorder_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE workorder_system;

CREATE TABLE IF NOT EXISTS app_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    department VARCHAR(50) NOT NULL,
    phone VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS ticket_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    publish_time DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS ticket (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    category_id BIGINT NOT NULL,
    creator_id BIGINT NOT NULL,
    assignee_id BIGINT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_ticket_category FOREIGN KEY (category_id) REFERENCES ticket_category(id),
    CONSTRAINT fk_ticket_creator FOREIGN KEY (creator_id) REFERENCES app_user(id),
    CONSTRAINT fk_ticket_assignee FOREIGN KEY (assignee_id) REFERENCES app_user(id)
);

CREATE TABLE IF NOT EXISTS ticket_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    operator_id BIGINT NOT NULL,
    content VARCHAR(1000) NOT NULL,
    status_after VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_log_ticket FOREIGN KEY (ticket_id) REFERENCES ticket(id),
    CONSTRAINT fk_log_operator FOREIGN KEY (operator_id) REFERENCES app_user(id)
);

INSERT INTO app_user (username, password, real_name, role, department, phone) VALUES
('admin', '123456', '系统管理员', 'ADMIN', '信息中心', '13800000001'),
('engineer', '123456', '李运维', 'ENGINEER', '网络运维组', '13800000002'),
('zhangsan', '123456', '张三', 'USER', '教务处', '13800000003');

INSERT INTO ticket_category (name, description) VALUES
('网络故障', '校园网、交换机、网络连接异常'),
('服务器维护', '服务不可用、接口报错、资源异常'),
('终端报修', '电脑、打印机、办公终端故障');
