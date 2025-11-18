-- This script creates the Authentication database (DB 1)
-- It ONLY stores user credentials and roles.

-- Create the database
CREATE DATABASE IF NOT EXISTS university_auth_db;
USE university_auth_db;

-- Create the users_auth table as required by the brief
CREATE TABLE IF NOT EXISTS users_auth (
user_id INT NOT NULL AUTO_INCREMENT,
username VARCHAR(50) NOT NULL,
password_hash VARCHAR(100) NOT NULL, -- bcrypt hashes are ~60 chars
role VARCHAR(20) NOT NULL,
status VARCHAR(20) DEFAULT 'ACTIVE',
last_login TIMESTAMP NULL,
PRIMARY KEY (user_id),
UNIQUE KEY username_UNIQUE (username)
) ENGINE=InnoDB;