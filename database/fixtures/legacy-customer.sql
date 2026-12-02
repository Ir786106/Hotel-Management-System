CREATE DATABASE hms_legacy_test;
USE hms_legacy_test;

CREATE TABLE customer (
    number VARCHAR(30) PRIMARY KEY,
    docunent VARCHAR(30),
    deposite DECIMAL(10,2)
) ENGINE = InnoDB;

INSERT INTO customer (number, docunent, deposite)
VALUES ('fixture-01', 'Synthetic', 13.42), ('fixture-02', NULL, NULL);
