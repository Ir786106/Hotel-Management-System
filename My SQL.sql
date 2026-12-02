-- Select your database
CREATE DATABASE IF NOT EXISTS hotelMS;
USE hotelMS;

-- Show databases (optional, for verification)
SHOW DATABASES;

-- Room table
CREATE TABLE IF NOT EXISTS room (
    roomnumber VARCHAR(20) PRIMARY KEY,
    availability VARCHAR(20),
    cleaning_status VARCHAR(20),
    price DECIMAL(10, 2),  -- Changed to DECIMAL for better handling of currency
    bed_type VARCHAR(20)
) ENGINE = InnoDB;

-- Customer table
CREATE TABLE IF NOT EXISTS customer (
    document VARCHAR(30),  -- Corrected spelling from 'docunent' to 'document'
    number VARCHAR(30) PRIMARY KEY,  -- Added PRIMARY KEY constraint
    name VARCHAR(30),
    gender VARCHAR(30),
    country VARCHAR(30),
    room VARCHAR(30),
    checkintotime VARCHAR(80),
    deposit DECIMAL(10, 2),  -- Changed to DECIMAL for better handling of currency
    checkout_time VARCHAR(80),
    status VARCHAR(20) DEFAULT 'Checked In'  -- Moved status column definition here
) ENGINE = InnoDB;

-- Employee table
CREATE TABLE IF NOT EXISTS employee (
    name VARCHAR(35),
    age INT,  -- Changed to INT for better data handling
    gender VARCHAR(20),
    job VARCHAR(20),
    salary DECIMAL(10, 2),  -- Changed to DECIMAL for better handling of currency
    phone VARCHAR(14),
    id VARCHAR(15) PRIMARY KEY,  -- Added PRIMARY KEY constraint
    email VARCHAR(50)
) ENGINE = InnoDB;

-- Driver table
CREATE TABLE IF NOT EXISTS driver (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    car_number_plate VARCHAR(30) NOT NULL UNIQUE,
    fare DECIMAL(10,2) NOT NULL,
    name VARCHAR(25),
    age INT,  -- Changed to INT for better data handling
    gender VARCHAR(20),
    company VARCHAR(20),
    carname VARCHAR(20),
    available VARCHAR(20),
    location VARCHAR(20)
) ENGINE = InnoDB;

-- Department table
CREATE TABLE IF NOT EXISTS department (
    department VARCHAR(80) PRIMARY KEY,
    budget DECIMAL(10, 2)  -- Changed to DECIMAL for better handling of currency
) ENGINE = InnoDB;

