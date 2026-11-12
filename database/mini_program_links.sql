CREATE TABLE IF NOT EXISTS mini_program_links (
    app_id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    path VARCHAR(1024) NOT NULL DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO mini_program_links (app_id, name) VALUES
('wxb9e506ed4f66afc4', '实时公交'),
('wx7643d5f831302ab0', '出行导航'),
('wx99007df82e840301', '菜鸟速递'),
('wx49a80525eebd2583', '交管12123'),
('wxebef735baa48c8fb', '招聘服务'),
('wx0c420300ea704fe7', '甘快办');
