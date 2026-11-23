CREATE TABLE IF NOT EXISTS mini_program_section_visibility (
    section VARCHAR(16) PRIMARY KEY,
    hidden BOOLEAN NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
