-- 养老服务预约表升级脚本
-- 添加预约编号字段和索引

USE smartcity;

-- 1. 添加预约编号字段
ALTER TABLE elderly_appointments 
ADD COLUMN appointment_no VARCHAR(32) AFTER id;

-- 2. 为现有记录生成预约编号
UPDATE elderly_appointments 
SET appointment_no = CONCAT('YL', DATE_FORMAT(created_at, '%Y%m%d%H%i%s'), LPAD(id, 3, '0'))
WHERE appointment_no IS NULL;

-- 3. 设置字段为唯一且非空
ALTER TABLE elderly_appointments 
MODIFY COLUMN appointment_no VARCHAR(32) UNIQUE NOT NULL COMMENT '预约编号';

-- 4. 添加索引
CREATE INDEX idx_appointment_no ON elderly_appointments(appointment_no);
CREATE INDEX idx_appointment_date_time ON elderly_appointments(appointment_date, appointment_time);
CREATE INDEX idx_user_id_date ON elderly_appointments(user_id, appointment_date);
CREATE INDEX idx_institution_status ON elderly_appointments(institution_id, status);

-- 5. 添加评分相关的约束
ALTER TABLE elderly_appointments 
ADD CONSTRAINT chk_rating CHECK (rating IS NULL OR (rating >= 0 AND rating <= 5));

-- 6. 添加预约时间约束（工作时间8:00-18:00）
ALTER TABLE elderly_appointments 
ADD CONSTRAINT chk_appointment_time CHECK (
    appointment_time >= '08:00:00' AND appointment_time <= '18:00:00'
);

-- 7. 添加老人年龄约束（60-120岁）
ALTER TABLE elderly_appointments 
ADD CONSTRAINT chk_elder_age CHECK (elder_age >= 60 AND elder_age <= 120);

-- 8. 更新表注释
ALTER TABLE elderly_appointments COMMENT = '养老服务预约表 - 包含完整的预约流程管理';

-- 显示表结构确认
DESCRIBE elderly_appointments;
