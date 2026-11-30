CREATE DATABASE IF NOT EXISTS currency_converter_transactions
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'appuser'@'localhost'
    IDENTIFIED BY 'ReplaceWithAStrongPassword';

GRANT SELECT, INSERT, CREATE, DROP, ALTER, REFERENCES, INDEX
    ON currency_converter_transactions.* TO 'appuser'@'localhost';
