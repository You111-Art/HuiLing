-- 已有库升级，上线新后端前执行一次
ALTER TABLE admin_users
    ADD COLUMN username VARCHAR(50) UNIQUE,
    ADD COLUMN password_hash VARCHAR(100),
    MODIFY role ENUM('SUPER_ADMIN','ADMIN','CUSTOMER_SERVICE','TOWN_CULTURE','GOVERNMENT_SERVICE','READONLY') NOT NULL DEFAULT 'ADMIN';
UPDATE admin_users SET username = phone WHERE username IS NULL;
-- 原只读账号保留记录，需超级管理员重新分配角色和启用
UPDATE admin_users SET status = 'DISABLED' WHERE role = 'READONLY';
