package com.example.projectmanagement.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // sys_user 表
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sys_user (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(100) NOT NULL UNIQUE," +
                "  password VARCHAR(255) NOT NULL," +
                "  real_name VARCHAR(100)," +
                "  email VARCHAR(100)," +
                "  phone VARCHAR(20)," +
                "  role_id INT DEFAULT 2," +
                "  role_name VARCHAR(50) DEFAULT '其他'," +
                "  status INT DEFAULT 1," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // 插入默认管理员账户
            try {
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, role_id, role_name, status) " +
                    "KEY (id) VALUES (1, 'admin', 'admin123', '管理员', 1, '管理员', 1)"
                );
            } catch (Exception e) {
                // 如果插入失败（比如记录已存在），忽略错误
            }

            // 插入测试用户
            try {
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (2, 'zhangsan', '123456', '张三', 'zhangsan@example.com', '13800001111', 2, '普通用户', 1)"
                );
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (3, 'lisi', '123456', '李四', 'lisi@example.com', '13800002222', 2, '普通用户', 1)"
                );
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (4, 'wangwu', 'zhongmao@123', '王五', 'wangwu@example.com', '13800003333', 2, '普通用户', 1)"
                );
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (5, 'chenliu', 'zhongmao@123', '陈六', 'chenliu@example.com', '13800004444', 3, '技术员', 1)"
                );
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (6, 'zhaoqi', 'zhongmao@123', '赵七', 'zhaoqi@example.com', '13800005555', 3, '技术员', 1)"
                );
                stmt.execute(
                    "MERGE INTO sys_user (id, username, password, real_name, email, phone, role_id, role_name, status) " +
                    "KEY (id) VALUES (7, 'sunba', 'zhongmao@123', '孙八', 'sunba@example.com', '13800006666', 3, '技术员', 1)"
                );
            } catch (Exception e) {
                // 如果插入失败，忽略错误
            }
            
            // product 表
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS product (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  product_name VARCHAR(200) NOT NULL," +
                "  product_code VARCHAR(100)," +
                "  category VARCHAR(100)," +
                "  cover_image VARCHAR(500)," +
                "  description TEXT," +
                "  documents VARCHAR(2000)," +
                "  status VARCHAR(50) DEFAULT '上架'," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // project 表
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS project (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  project_name VARCHAR(200) NOT NULL," +
                "  project_code VARCHAR(100)," +
                "  project_type VARCHAR(100)," +
                "  manager_id BIGINT," +
                "  manager_name VARCHAR(100)," +
                "  start_date DATE," +
                "  end_date DATE," +
                "  budget DECIMAL(19,2)," +
                "  estimated_cost DECIMAL(19,2)," +
                "  status VARCHAR(50) DEFAULT 'ACTIVE'," +
                "  project_process VARCHAR(500)," +
                "  attachment_urls TEXT," +
                "  description TEXT," +
                "  confidential TEXT," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // 兼容已有数据库：添加 confidential 字段
            try {
                stmt.execute("ALTER TABLE project ADD COLUMN confidential TEXT");
            } catch (Exception ignored) {
                // 字段已存在则忽略
            }

            // 插入测试项目数据
            try {
                stmt.execute(
                    "INSERT INTO project (project_name, project_code, project_type, manager_id, manager_name, start_date, end_date, budget, estimated_cost, status, description, project_process, create_time, update_time, deleted) " +
                    "SELECT '泉州智慧园区智能化工程', 'P2026-001', '智能化', 1, '管理员', '2026-01-15', '2026-08-30', 580000.00, 520000.00, 'ACTIVE', '园区综合布线、视频监控、门禁考勤、停车场管理等智能化系统建设', '售前,签订合同,采购,施工', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM project WHERE project_code = 'P2026-001')"
                );
                stmt.execute(
                    "INSERT INTO project (project_name, project_code, project_type, manager_id, manager_name, start_date, end_date, budget, estimated_cost, status, description, project_process, create_time, update_time, deleted) " +
                    "SELECT '办公楼网络改造', 'P2026-002', '网络工程', 2, '张三', '2026-03-01', '2026-06-15', 120000.00, 98000.00, 'ACTIVE', '办公楼5层网络综合布线改造，含光纤铺设和交换机更换', '售前,签订合同,采购', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM project WHERE project_code = 'P2026-002')"
                );
                stmt.execute(
                    "INSERT INTO project (project_name, project_code, project_type, manager_id, manager_name, start_date, end_date, budget, estimated_cost, status, description, project_process, create_time, update_time, deleted) " +
                    "SELECT '食堂监控系统安装', 'P2026-003', '安防监控', 3, '李四', '2026-02-10', '2026-04-20', 85000.00, 72000.00, 'COMPLETED', '食堂区域32路高清监控系统安装及配套网络建设', '售前,签订合同,采购,施工,验收,收款,售后,项目结束', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM project WHERE project_code = 'P2026-003')"
                );
                stmt.execute(
                    "INSERT INTO project (project_name, project_code, project_type, manager_id, manager_name, start_date, end_date, budget, estimated_cost, status, description, project_process, create_time, update_time, deleted) " +
                    "SELECT '会议室音视频改造', 'P2026-004', '智能化', 4, '王五', '2026-05-01', '2026-07-31', 200000.00, 165000.00, 'ACTIVE', '3间大会议室音视频系统升级，含LED屏、投影、会议主机及音响设备', '售前,签订合同', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM project WHERE project_code = 'P2026-004')"
                );
                stmt.execute(
                    "INSERT INTO project (project_name, project_code, project_type, manager_id, manager_name, start_date, end_date, budget, estimated_cost, status, description, project_process, create_time, update_time, deleted) " +
                    "SELECT '厂区门禁道闸系统', 'P2026-005', '安防监控', 2, '张三', '2026-04-15', '2026-06-30', 150000.00, 128000.00, 'ACTIVE', '厂区大门3进3出车牌识别道闸及人行通道门禁系统', '售前,签订合同,采购,施工', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM project WHERE project_code = 'P2026-005')"
                );
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 兼容已有数据库：offline_expense 表增加九宫格附件字段
            String[] offlineAlterColumns = {
                "invoice_url TEXT", "invoice_url2 TEXT", "invoice_url3 TEXT",
                "receipt_url TEXT", "receipt_url2 TEXT", "receipt_url3 TEXT",
                "payment_url TEXT", "payment_url2 TEXT", "payment_url3 TEXT"
            };
            for (String col : offlineAlterColumns) {
                try {
                    stmt.execute("ALTER TABLE offline_expense ADD COLUMN " + col);
                } catch (Exception ignored) {
                    // 字段已存在则忽略
                }
            }
            // 迁移旧数据：invoice_url1 -> invoice_url 等
            String[][] migrations = {
                {"invoice_url1", "invoice_url"}, {"receipt_url1", "receipt_url"}, {"payment_url1", "payment_url"}
            };
            for (String[] m : migrations) {
                try {
                    stmt.execute("UPDATE offline_expense SET " + m[1] + " = " + m[0] + " WHERE " + m[1] + " IS NULL AND " + m[0] + " IS NOT NULL");
                } catch (Exception ignored) {}
            }

            // 兼容已有数据库：repair_flow_config 表增加 max_transfer_count 字段
            try {
                stmt.execute("ALTER TABLE repair_flow_config ADD COLUMN max_transfer_count INT DEFAULT 0");
            } catch (Exception ignored) {
            }

            // 兼容已有数据库：warranty 表增加 transfer_count 字段
            try {
                stmt.execute("ALTER TABLE warranty ADD COLUMN transfer_count INT DEFAULT 0");
            } catch (Exception ignored) {
            }

            // 兼容已有数据库：expense 表增加多附件字段
            String[] expenseCols = {"invoice_url2 TEXT", "invoice_url3 TEXT", "receipt_url2 TEXT", "receipt_url3 TEXT", "payment_url2 TEXT", "payment_url3 TEXT"};
            for (String col : expenseCols) {
                try { stmt.execute("ALTER TABLE expense ADD COLUMN " + col); } catch (Exception ignored) {}
            }

            // 兼容已有数据库：material_apply 表增加 doc_types 和 update_time 字段
            String[] materialCols = {"doc_types VARCHAR(500)", "update_time TIMESTAMP"};
            for (String col : materialCols) {
                try { stmt.execute("ALTER TABLE material_apply ADD COLUMN " + col); } catch (Exception ignored) {}
            }

            // contract table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS contract (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  contract_name VARCHAR(200)," +
                "  contract_code VARCHAR(100)," +
                "  project_id BIGINT," +
                "  project_name VARCHAR(200)," +
                "  party_a VARCHAR(200)," +
                "  party_b VARCHAR(200)," +
                "  amount DECIMAL(19,2)," +
                "  sign_date DATE," +
                "  expire_date DATE," +
                "  status VARCHAR(50) DEFAULT 'ACTIVE'," +
                "  description TEXT," +
                "  contract_type VARCHAR(50) DEFAULT 'sale'," +
                "  attachment_url VARCHAR(1000)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // receipt 表 - 收款
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS receipt (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  project_id BIGINT," +
                "  project_name VARCHAR(200)," +
                "  contract_id BIGINT," +
                "  contract_code VARCHAR(100)," +
                "  amount DECIMAL(19,2)," +
                "  payer VARCHAR(100)," +
                "  receipt_date TIMESTAMP," +
                "  payment_method VARCHAR(50)," +
                "  description TEXT," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // payment 表 - 付款
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS payment (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  project_id BIGINT," +
                "  project_name VARCHAR(200)," +
                "  contract_id BIGINT," +
                "  contract_code VARCHAR(100)," +
                "  amount DECIMAL(19,2)," +
                "  payee VARCHAR(100)," +
                "  payment_date TIMESTAMP," +
                "  payment_method VARCHAR(50)," +
                "  description TEXT," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // progress 表 - 进度
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS progress (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  project_id BIGINT," +
                "  project_name VARCHAR(200)," +
                "  phase_name VARCHAR(100)," +
                "  progress INT DEFAULT 0," +
                "  status VARCHAR(50)," +
                "  plan_start_date TIMESTAMP," +
                "  plan_end_date TIMESTAMP," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // expense 表 - 费用报销（与 Expense.java 实体类一致）
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS expense (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id BIGINT," +
                "  applicant VARCHAR(100)," +
                "  expense_type VARCHAR(50)," +
                "  amount DECIMAL(19,2)," +
                "  expense_description TEXT," +
                "  expense_date VARCHAR(50)," +
                "  expense_status VARCHAR(50) DEFAULT 'SUBMITTED'," +
                "  approver_id BIGINT," +
                "  approve_remark TEXT," +
                "  invoice_url VARCHAR(2000)," +
                "  receipt_url VARCHAR(2000)," +
                "  payment_url VARCHAR(2000)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // outing 表 - 外出
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS outing (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id BIGINT," +
                "  applicant VARCHAR(100)," +
                "  outing_type VARCHAR(50)," +
                "  destination VARCHAR(255)," +
                "  reason TEXT," +
                "  start_time VARCHAR(50)," +
                "  end_time VARCHAR(50)," +
                "  status VARCHAR(50) DEFAULT '待审批'," +
                "  approver_id BIGINT," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // sys_setting 表 - 系统设置
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sys_setting (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  setting_key VARCHAR(100) NOT NULL UNIQUE," +
                "  setting_value VARCHAR(500)" +
                ")"
            );
            
            // user_permission 表 - 用户权限
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS user_permission (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id BIGINT NOT NULL," +
                "  module VARCHAR(100) NOT NULL," +
                "  can_view BOOLEAN DEFAULT TRUE," +
                "  can_add BOOLEAN DEFAULT TRUE," +
                "  can_edit BOOLEAN DEFAULT TRUE," +
                "  can_delete BOOLEAN DEFAULT TRUE" +
                ")"
            );
            
            // 为预置用户初始化权限
            String[] permModules = {"home", "project", "contract", "finance", "outing", "expense",
                "product-list", "rules", "invoice", "settings", "workbench", "warranty",
                "customer", "supplier", "quote", "material-apply", "material-cost",
                "meeting-minutes", "absence-record", "product-catalog"};
            for (long userId : new long[]{1, 2, 3, 4, 5, 6, 7}) {
                for (String module : permModules) {
                    try {
                        stmt.execute(
                            "INSERT INTO user_permission (user_id, module, can_view, can_add, can_edit, can_delete) " +
                            "SELECT " + userId + ", '" + module + "', TRUE, TRUE, TRUE, TRUE " +
                            "WHERE NOT EXISTS (SELECT 1 FROM user_permission WHERE user_id = " + userId + " AND module = '" + module + "')"
                        );
                    } catch (Exception ignored) {}
                }
            }
            
            // sys_attachment 表 - 附件
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sys_attachment (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  biz_type VARCHAR(100)," +
                "  biz_id BIGINT," +
                "  file_name VARCHAR(500)," +
                "  file_path VARCHAR(1000)," +
                "  file_size BIGINT," +
                "  file_type VARCHAR(100)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // work_task 表 - 交办事务
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS work_task (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  title VARCHAR(255)," +
                "  content TEXT," +
                "  deadline TIMESTAMP," +
                "  progress TEXT," +
                "  completed INT DEFAULT 0," +
                "  assign_to_user_id BIGINT," +
                "  assign_to_user_name VARCHAR(255)," +
                "  create_user_id BIGINT," +
                "  create_user_name VARCHAR(255)," +
                "  attachments TEXT," +
                "  submit_time TIMESTAMP," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );
            
            // sys_role 表
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sys_role (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  role_name VARCHAR(100) NOT NULL," +
                "  role_code VARCHAR(50) NOT NULL UNIQUE," +
                "  description VARCHAR(500)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // sys_role_permission 表
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sys_role_permission (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  role_id BIGINT NOT NULL," +
                "  module VARCHAR(100) NOT NULL," +
                "  can_view BOOLEAN DEFAULT FALSE," +
                "  can_add BOOLEAN DEFAULT FALSE," +
                "  can_edit BOOLEAN DEFAULT FALSE," +
                "  can_delete BOOLEAN DEFAULT FALSE" +
                ")"
            );

            // 插入默认角色
            try {
                stmt.execute(
                    "INSERT INTO sys_role (id, role_name, role_code, description, create_time, update_time, deleted) " +
                    "SELECT 1, '管理员', 'admin', '系统管理员，拥有全部权限', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'admin')"
                );
                stmt.execute(
                    "INSERT INTO sys_role (id, role_name, role_code, description, create_time, update_time, deleted) " +
                    "SELECT 2, '财务人员', 'finance', '财务人员，负责财务、合同、发票、费用、客户、供应商相关操作', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'finance')"
                );
                stmt.execute(
                    "INSERT INTO sys_role (id, role_name, role_code, description, create_time, update_time, deleted) " +
                    "SELECT 3, '技术人员', 'technician', '技术人员，负责项目查看编辑、售后、产品、物料相关操作', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'technician')"
                );
                stmt.execute(
                    "INSERT INTO sys_role (id, role_name, role_code, description, create_time, update_time, deleted) " +
                    "SELECT 4, '销售人员', 'sales', '销售人员，负责项目、合同、客户、报价、产品相关操作', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0 " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'sales')"
                );
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 插入默认角色权限模板
            // 管理员：全部模块全部权限
            String[] allModules = {"home", "project", "contract", "finance", "outing", "expense",
                "product-list", "rules", "invoice", "settings", "workbench", "warranty",
                "customer", "supplier", "quote", "material-apply", "material-cost",
                "meeting-minutes", "absence-record", "product-catalog"};
            for (String module : allModules) {
                try {
                    stmt.execute(
                        "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                        "SELECT 1, '" + module + "', TRUE, TRUE, TRUE, TRUE " +
                        "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 1 AND module = '" + module + "')"
                    );
                } catch (Exception ignored) {}
            }

            // 财务人员：home(查看), finance(全部), contract(全部), invoice(全部), expense(全部), customer(全部), supplier(全部)
            try {
                stmt.execute(
                    "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                    "SELECT 2, 'home', TRUE, FALSE, FALSE, FALSE " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 2 AND module = 'home')"
                );
            } catch (Exception ignored) {}
            String[] financeFullModules = {"finance", "contract", "invoice", "expense", "customer", "supplier"};
            for (String module : financeFullModules) {
                try {
                    stmt.execute(
                        "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                        "SELECT 2, '" + module + "', TRUE, TRUE, TRUE, TRUE " +
                        "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 2 AND module = '" + module + "')"
                    );
                } catch (Exception ignored) {}
            }

            // 技术人员：home(查看), project(查看+编辑), warranty(全部), product-list(全部), material-apply(全部), material-cost(全部)
            try {
                stmt.execute(
                    "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                    "SELECT 3, 'home', TRUE, FALSE, FALSE, FALSE " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 3 AND module = 'home')"
                );
                stmt.execute(
                    "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                    "SELECT 3, 'project', TRUE, FALSE, TRUE, FALSE " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 3 AND module = 'project')"
                );
            } catch (Exception ignored) {}
            String[] techFullModules = {"warranty", "product-list", "material-apply", "material-cost"};
            for (String module : techFullModules) {
                try {
                    stmt.execute(
                        "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                        "SELECT 3, '" + module + "', TRUE, TRUE, TRUE, TRUE " +
                        "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 3 AND module = '" + module + "')"
                    );
                } catch (Exception ignored) {}
            }

            // 销售人员：home(查看), project(全部), contract(全部), customer(全部), quote(全部), product-list(全部)
            try {
                stmt.execute(
                    "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                    "SELECT 4, 'home', TRUE, FALSE, FALSE, FALSE " +
                    "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 4 AND module = 'home')"
                );
            } catch (Exception ignored) {}
            String[] salesFullModules = {"project", "contract", "customer", "quote", "product-list"};
            for (String module : salesFullModules) {
                try {
                    stmt.execute(
                        "INSERT INTO sys_role_permission (role_id, module, can_view, can_add, can_edit, can_delete) " +
                        "SELECT 4, '" + module + "', TRUE, TRUE, TRUE, TRUE " +
                        "WHERE NOT EXISTS (SELECT 1 FROM sys_role_permission WHERE role_id = 4 AND module = '" + module + "')"
                    );
                } catch (Exception ignored) {}
            }

            // material_apply 表 - 资料申请
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS material_apply (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id BIGINT," +
                "  applicant VARCHAR(255)," +
                "  project_id BIGINT," +
                "  project_name VARCHAR(255)," +
                "  doc_types VARCHAR(500)," +
                "  materials TEXT," +
                "  apply_date DATE," +
                "  status VARCHAR(50)," +
                "  approver_id BIGINT," +
                "  approve_remark VARCHAR(500)," +
                "  watermarked_files TEXT," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );

            // warranty 表 - 报修工单
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS warranty (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  order_no VARCHAR(50) NOT NULL UNIQUE," +
                "  order_type VARCHAR(20) NOT NULL DEFAULT '维修工单'," +
                "  serial_no VARCHAR(100)," +
                "  plate_no VARCHAR(50)," +
                "  customer_name VARCHAR(200)," +
                "  contact_phone VARCHAR(50)," +
                "  customer_address VARCHAR(500)," +
                "  fault_description TEXT," +
                "  status VARCHAR(20) NOT NULL DEFAULT '待安装/维修'," +
                "  create_user_id BIGINT," +
                "  create_user_name VARCHAR(100)," +
                "  assign_to_user_id BIGINT," +
                "  assign_to_user_name VARCHAR(100)," +
                "  handle_result VARCHAR(20)," +
                "  handle_content TEXT," +
                "  rating INT," +
                "  rating_comment TEXT," +
                "  hang_reason TEXT," +
                "  hang_estimate_time VARCHAR(50)," +
                "  hang_time TIMESTAMP," +
                "  transfer_reason TEXT," +
                "  transfer_to_user_id BIGINT," +
                "  transfer_to_user_name VARCHAR(100)," +
                "  assign_time TIMESTAMP," +
                "  handle_time TIMESTAMP," +
                "  return_time TIMESTAMP," +
                "  close_time TIMESTAMP," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // warranty_log 表 - 工单操作日志
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS warranty_log (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  warranty_id BIGINT NOT NULL," +
                "  order_no VARCHAR(50)," +
                "  action VARCHAR(50) NOT NULL," +
                "  action_detail TEXT," +
                "  operator_user_id BIGINT," +
                "  operator_user_name VARCHAR(100)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );

            // warranty_attachment 表 - 工单附件（图片）
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS warranty_attachment (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  warranty_id BIGINT NOT NULL," +
                "  log_id BIGINT," +
                "  action VARCHAR(50)," +
                "  file_name VARCHAR(500)," +
                "  file_path VARCHAR(1000) NOT NULL," +
                "  file_size BIGINT," +
                "  file_type VARCHAR(100)," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // repair_flow_config 表 - 报修流程环节配置
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS repair_flow_config (" +
                "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "  stage_order INT NOT NULL," +
                "  stage_name VARCHAR(100)," +
                "  user_ids VARCHAR(500)," +
                "  user_names VARCHAR(500)," +
                "  time_limit INT DEFAULT 0," +
                "  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  deleted INT DEFAULT 0" +
                ")"
            );

            // warranty 表列迁移：如果旧表已存在，补充新字段
            try {
                String[] warrantyAlterStatements = {
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS order_no VARCHAR(50)",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS order_type VARCHAR(20) DEFAULT '维修工单'",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS plate_no VARCHAR(50)",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS customer_address VARCHAR(500)",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS handle_content TEXT",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS hang_reason TEXT",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS hang_estimate_time VARCHAR(50)",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS hang_time TIMESTAMP",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS transfer_reason TEXT",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS transfer_to_user_id BIGINT",
                    "ALTER TABLE warranty ADD COLUMN IF NOT EXISTS transfer_to_user_name VARCHAR(100)"
                };
                for (String sql : warrantyAlterStatements) {
                    try { stmt.execute(sql); } catch (Exception ignored) {}
                }
                // 为已有旧数据的工单生成 order_no（仅处理 order_no 为 NULL 的记录）
                try {
                    String updateOrderNo = "UPDATE warranty SET order_no = CONCAT('WX', FORMATDATETIME(create_time, 'yyyyMMdd'), LPAD(id, 4, '0')) WHERE order_no IS NULL OR order_no = ''";
                    int updated = stmt.executeUpdate(updateOrderNo);
                    if (updated > 0) {
                        System.out.println("已为 " + updated + " 条旧工单补充 order_no");
                    }
                } catch (Exception ignored) {}
            } catch (Exception e) {}

            // repair_flow_config 表列迁移：补充 time_limit 字段
            try {
                stmt.execute("ALTER TABLE repair_flow_config ADD COLUMN IF NOT EXISTS time_limit INT DEFAULT 0");
            } catch (Exception ignored) {}

            // 尝试ALTER添加缺失列到已存在的表
            try {
                String[] alterStatements = {
                    "ALTER TABLE contract ADD COLUMN IF NOT EXISTS party_b VARCHAR(200)",
                    "ALTER TABLE contract ADD COLUMN IF NOT EXISTS description TEXT",
                    "ALTER TABLE contract ADD COLUMN IF NOT EXISTS contract_type VARCHAR(50) DEFAULT 'sale'",
                    "ALTER TABLE contract ADD COLUMN IF NOT EXISTS status VARCHAR(50) DEFAULT '生效中'",
                    "ALTER TABLE contract ADD COLUMN IF NOT EXISTS deleted INT DEFAULT 0"
                };
                for (String sql : alterStatements) {
                    try {
                        stmt.execute(sql);
                    } catch (Exception ignored) {}
                }
            } catch (Exception e) {}
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
