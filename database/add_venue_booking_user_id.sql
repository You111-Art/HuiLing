-- 为 venue_bookings 表添加 user_id 字段
ALTER TABLE venue_bookings
    ADD COLUMN user_id BIGINT NULL COMMENT '预约用户ID' AFTER booking_number,
    ADD INDEX idx_user_id (user_id);

-- 验证结果
SELECT id, booking_number, user_id, venue_name, status FROM venue_bookings;
