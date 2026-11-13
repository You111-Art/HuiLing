CREATE TABLE IF NOT EXISTS industry_entry (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  kind VARCHAR(12) NOT NULL,
  title VARCHAR(120) NOT NULL,
  details TEXT NOT NULL,
  location VARCHAR(120) NOT NULL DEFAULT '',
  phone VARCHAR(25) NOT NULL DEFAULT '',
  work_date DATE NULL,
  owner_id BIGINT NULL,
  dispatch_note VARCHAR(250) NOT NULL DEFAULT '',
  state VARCHAR(12) NOT NULL DEFAULT '待调度',
  INDEX idx_industry_kind (kind, id),
  INDEX idx_industry_owner (owner_id, kind, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
