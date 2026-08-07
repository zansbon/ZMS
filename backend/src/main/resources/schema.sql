-- 项目表
CREATE TABLE IF NOT EXISTS project (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(255),
    project_code VARCHAR(255),
    project_type VARCHAR(255),
    manager_id BIGINT,
    manager_name VARCHAR(255),
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    budget DECIMAL(19,2),
    status VARCHAR(255),
    description TEXT,
    confidential TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 合同表
CREATE TABLE IF NOT EXISTS contract (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_name VARCHAR(255),
    contract_code VARCHAR(255),
    project_id BIGINT,
    project_name VARCHAR(255),
    party_a VARCHAR(255),
    amount DECIMAL(19,2),
    sign_date TIMESTAMP,
    expire_date TIMESTAMP,
    status VARCHAR(255),
    remark TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 进度表
CREATE TABLE IF NOT EXISTS progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT,
    project_name VARCHAR(255),
    phase_name VARCHAR(255),
    progress INT,
    status VARCHAR(255),
    plan_start_date TIMESTAMP,
    plan_end_date TIMESTAMP,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 收入表
CREATE TABLE IF NOT EXISTS receipt (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT,
    project_name VARCHAR(255),
    contract_id BIGINT,
    contract_code VARCHAR(255),
    amount DECIMAL(19,2),
    payer VARCHAR(255),
    receipt_date TIMESTAMP,
    payment_method VARCHAR(255),
    description TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 支出表
CREATE TABLE IF NOT EXISTS payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT,
    project_name VARCHAR(255),
    contract_id BIGINT,
    contract_code VARCHAR(255),
    amount DECIMAL(19,2),
    payee VARCHAR(255),
    payment_date TIMESTAMP,
    payment_method VARCHAR(255),
    description TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255),
    password VARCHAR(255),
    real_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(255),
    role_id BIGINT,
    status INT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 初始化测试数据
INSERT INTO project (project_name, project_code, project_type, manager_name, start_date, end_date, budget, status, create_time, update_time, deleted) VALUES
('智能化项目', 'P001', '智能化', '张三', '2026-01-01', '2026-06-30', 500000.00, '进行中', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('办公楼装修', 'P002', '装修', '李四', '2026-02-01', '2026-04-30', 300000.00, '已完成', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO contract (contract_name, contract_code, project_id, project_name, party_a, amount, sign_date, expire_date, status, create_time, update_time, deleted) VALUES
('智能化系统合同', 'C001', 1, '智能化项目', '甲方公司A', 450000.00, '2026-01-05', '2026-06-30', '执行中', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('装修施工合同', 'C002', 2, '办公楼装修', '甲方公司B', 280000.00, '2026-02-01', '2026-04-30', '已完成', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO progress (project_id, project_name, phase_name, progress, status, plan_start_date, plan_end_date, create_time, update_time, deleted) VALUES
(1, '智能化项目', '需求分析', 100, '已完成', '2026-01-01', '2026-01-31', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(1, '智能化项目', '系统设计', 60, '进行中', '2026-02-01', '2026-02-28', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(1, '智能化项目', '开发实施', 0, '未开始', '2026-03-01', '2026-05-31', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO receipt (project_id, project_name, contract_id, contract_code, amount, payer, receipt_date, payment_method, create_time, update_time, deleted) VALUES
(1, '智能化项目', 1, 'C001', 100000.00, '甲方公司A', '2026-01-15', '银行转账', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO payment (project_id, project_name, contract_id, contract_code, amount, payee, payment_date, payment_method, create_time, update_time, deleted) VALUES
(2, '办公楼装修', 2, 'C002', 50000.00, '装修公司', '2026-02-10', '银行转账', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_user (username, password, real_name, email, phone, role_id, status, create_time, update_time, deleted) VALUES
('admin', 'admin123', '管理员', 'admin@example.com', '13800138000', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
