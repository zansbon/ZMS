-- 为支出表添加发票URL字段
ALTER TABLE payment ADD COLUMN IF NOT EXISTS invoice_url VARCHAR(500);
