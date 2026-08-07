-- 为收入表添加发票URL字段
ALTER TABLE receipt ADD COLUMN IF NOT EXISTS invoice_url VARCHAR(500);
