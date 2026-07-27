CREATE USER account_user WITH PASSWORD 'account_password';
CREATE DATABASE account_db OWNER account_user;

CREATE USER transfer_user WITH PASSWORD 'transfer_password';
CREATE DATABASE transfer_db OWNER transfer_user;