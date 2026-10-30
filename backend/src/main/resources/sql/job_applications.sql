-- 职位投递申请表
CREATE TABLE IF NOT EXISTS `job_applications` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `application_no`    VARCHAR(30)  NOT NULL UNIQUE COMMENT '申请编号',
    `job_id`            BIGINT       NOT NULL COMMENT '关联职位ID',
    `job_title`         VARCHAR(100) DEFAULT NULL COMMENT '职位名称（冗余）',
    `company`           VARCHAR(100) DEFAULT NULL COMMENT '公司名称（冗余）',
    `user_id`           BIGINT       DEFAULT NULL COMMENT '投递用户ID',
    `applicant_name`    VARCHAR(50)  NOT NULL COMMENT '申请人姓名',
    `applicant_phone`   VARCHAR(20)  NOT NULL COMMENT '申请人手机号',
    `applicant_email`   VARCHAR(100) DEFAULT NULL COMMENT '申请人邮箱',
    `introduction`      TEXT         DEFAULT NULL COMMENT '自我介绍',
    `resume_file_name`  VARCHAR(200) DEFAULT NULL COMMENT '简历原始文件名',
    `resume_file_path`  VARCHAR(500) DEFAULT NULL COMMENT '简历存储路径',
    `resume_file_size`  BIGINT       DEFAULT NULL COMMENT '简历文件大小（字节）',
    `status`            VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '申请状态',
    `feedback`          TEXT         DEFAULT NULL COMMENT 'HR反馈',
    `interview_time`    DATETIME     DEFAULT NULL COMMENT '面试时间',
    `interview_location` VARCHAR(200) DEFAULT NULL COMMENT '面试地点',
    `created_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_application_no` (`application_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_job_id` (`job_id`),
    KEY `idx_applicant_phone` (`applicant_phone`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位投递申请表';

-- 修复旧表中多余的 applied_at 字段（如果存在则设置默认值）
-- 在 MySQL 客户端或 Navicat 中执行以下语句：
ALTER TABLE job_applications
    MODIFY COLUMN applied_at DATETIME NULL DEFAULT CURRENT_TIMESTAMP;
