DROP DATABASE IF EXISTS currency_converter;
CREATE DATABASE currency_converter
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE currency_converter;

CREATE TABLE currencies (
    code CHAR(3) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    usd_per_unit DECIMAL(14, 8) NOT NULL CHECK (usd_per_unit > 0)
);

INSERT INTO currencies (code, name, usd_per_unit) VALUES
    ('USD', 'US Dollar', 1.00000000),
    ('EUR', 'Euro', 1.08000000),
    ('GBP', 'British Pound', 1.27000000),
    ('JPY', 'Japanese Yen', 0.00670000),
    ('CAD', 'Canadian Dollar', 0.74000000),
    ('AUD', 'Australian Dollar', 0.66000000),
    ('CHF', 'Swiss Franc', 1.12000000),
    ('CNY', 'Chinese Yuan', 0.14000000),
    ('MXN', 'Mexican Peso', 0.05800000);

DROP USER IF EXISTS 'appuser'@'localhost';
CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'ReplaceWithAStrongPassword';

GRANT SELECT, INSERT ON currency_converter.currencies TO 'appuser'@'localhost';