-- 添加管理员账号脚本
-- 使用方法：在 MySQL 中执行此脚本，然后使用手机号 13800138000 和任意验证码登录

USE smartcity;

-- 检查是否已存在该管理员账号
SELECT * FROM users WHERE phone = '13800138000';

-- 如果不存在，插入管理员账号
-- openid 使用特殊前缀 'admin_' 来标识管理员账号
INSERT INTO users (
    openid,
    phone,
    nickname,
    real_name,
    gender,
    status,
    points,
    level,
    login_count,
    created_at,
    updated_at,
    last_login_at
) VALUES (
    'admin_13800138000',           -- openid（管理员特殊标识）
    '13800138000',                 -- 手机号
    '系统管理员',                   -- 昵称
    '管理员',                       -- 真实姓名
    0,                             -- 性别（0-未知）
    1,                             -- 状态（1-正常）
    0,                             -- 积分
    10,                            -- 等级（10表示管理员）
    0,                             -- 登录次数
    NOW(),                         -- 创建时间
    NOW(),                         -- 更新时间
    NULL                           -- 最后登录时间
)
ON DUPLICATE KEY UPDATE
    nickname = '系统管理员',
    real_name = '管理员',
    level = 10,
    status = 1,
    updated_at = NOW();

-- 再添加一个测试管理员账号
INSERT INTO users (
    openid,
    phone,
    nickname,
    real_name,
    gender,
    status,
    points,
    level,
    login_count,
    created_at,
    updated_at,
    last_login_at
) VALUES (
    'admin_13900139000',
    '13900139000',
    '测试管理员',
    '测试员',
    0,
    1,
    0,
    10,
    0,
    NOW(),
    NOW(),
    NULL
)
ON DUPLICATE KEY UPDATE
    nickname = '测试管理员',
    real_name = '测试员',
    level = 10,
    status = 1,
    updated_at = NOW();

-- 查看创建的管理员账号
SELECT 
    id,
    openid,
    phone,
    nickname,
    real_name,
    level,
    status,
    created_at
FROM users 
WHERE phone IN ('13800138000', '13900139000');

-- 说明：
-- 1. 管理员账号的 level 字段设置为 10，普通用户为 1
-- 2. 登录时使用手机号 + 短信验证码（开发环境可以使用任意验证码如 123456）
-- 3. 如果后端有短信验证码校验，需要在开发环境关闭或使用固定验证码
-- 4. 建议在 .env.development 中配置 VITE_ADMIN_PHONES=13800138000,13900139000
