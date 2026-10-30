-- 修复用户反馈表device_info字段长度问题
-- 执行时间: 2025-09-29

USE smartcity;

-- 修改device_info字段长度从VARCHAR(200)增加到VARCHAR(500)
ALTER TABLE user_feedback MODIFY COLUMN device_info VARCHAR(500) COMMENT '设备信息';

-- 验证修改结果
DESCRIBE user_feedback;

-- 显示修改完成信息
SELECT 'device_info字段长度已修改为VARCHAR(500)' AS status;
