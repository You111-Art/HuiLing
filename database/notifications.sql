CREATE TABLE IF NOT EXISTS notifications (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL,
 event_id VARCHAR(128) NOT NULL,
 business_id VARCHAR(128) NOT NULL,
 title VARCHAR(200) NOT NULL,
 content VARCHAR(4000) NOT NULL,
 read_at DATETIME NULL,
 created_at DATETIME NOT NULL,
 UNIQUE KEY uk_notification_event (event_id),
 KEY idx_notification_user_created (user_id, created_at, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
