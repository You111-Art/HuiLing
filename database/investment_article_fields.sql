-- 已创建招商信息表的数据库执行一次；新数据库使用 investment.sql。
ALTER TABLE investment_articles
 ADD COLUMN publish_date DATE NULL,
 ADD COLUMN original_url VARCHAR(2000) NULL;
