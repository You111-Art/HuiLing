-- 上线前先执行此只读检查；如有结果，人工核实账号归属后处理，禁止自动合并账号。
SELECT phone, COUNT(*) AS account_count
FROM users WHERE phone IS NOT NULL
GROUP BY phone HAVING COUNT(*) > 1;

-- 确认检查无重复且该唯一索引不存在后执行。项目 ddl-auto=none，不会自动建索引。
-- MySQL 唯一索引允许多条 NULL；历史空字符串请先核实并转为 NULL。
ALTER TABLE users ADD UNIQUE INDEX uk_users_phone (phone);
