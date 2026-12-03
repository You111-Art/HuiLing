CREATE TABLE IF NOT EXISTS mini_program_button_priorities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    builtin_key VARCHAR(96) UNIQUE,
    button_id BIGINT UNIQUE,
    priority INT NOT NULL,
    FOREIGN KEY (button_id) REFERENCES mini_program_buttons(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
