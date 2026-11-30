-- 后台管理员账号表（独立于小程序用户 users 表）
CREATE TABLE IF NOT EXISTS admin_users (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '管理员ID',
    phone       VARCHAR(20)  NOT NULL UNIQUE COMMENT '联系手机号',
    username VARCHAR(50) UNIQUE,
    password_hash VARCHAR(100),
    nickname    VARCHAR(50)  NOT NULL COMMENT '昵称',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    avatar      VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    role        ENUM('SUPER_ADMIN','ADMIN','CUSTOMER_SERVICE','TOWN_CULTURE','GOVERNMENT_SERVICE','READONLY') NOT NULL DEFAULT 'ADMIN' COMMENT '角色',
    status      ENUM('PENDING','ACTIVE','DISABLED') NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审批 ACTIVE已启用 DISABLED已禁用',
    last_login_at DATETIME   DEFAULT NULL COMMENT '最后登录时间',
    login_count INT          DEFAULT 0 COMMENT '登录次数',
    remark      VARCHAR(200) DEFAULT NULL COMMENT '备注',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台管理员账号表';

-- 初始超级管理员（手机号 13800138000，已激活）
INSERT IGNORE INTO admin_users (phone, nickname, real_name, role, status)
VALUES ('13800138000', '超级管理员', '系统管理员', 'SUPER_ADMIN', 'ACTIVE');
