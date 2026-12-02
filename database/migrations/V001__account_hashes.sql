CREATE TABLE IF NOT EXISTS app_account (
    username VARCHAR(64) PRIMARY KEY,
    password_salt BINARY(16) NOT NULL,
    password_hash BINARY(32) NOT NULL,
    role ENUM('RECEPTION', 'ADMIN') NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE = InnoDB;
