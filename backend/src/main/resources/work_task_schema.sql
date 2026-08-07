-- 创建交办事务表
CREATE TABLE IF NOT EXISTS work_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    content TEXT,
    deadline TIMESTAMP,
    progress TEXT,
    completed INT DEFAULT 0,
    assign_to_user_id BIGINT,
    assign_to_user_name VARCHAR(255),
    create_user_id BIGINT,
    create_user_name VARCHAR(255),
    submit_time TIMESTAMP,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);