CREATE TABLE IF NOT EXISTS room_reservation (
    reference CHAR(36) PRIMARY KEY,
    roomnumber VARCHAR(20) NOT NULL,
    guest_name VARCHAR(30) NOT NULL,
    arrival_date DATE NOT NULL,
    departure_date DATE NOT NULL,
    status ENUM('CONFIRMED', 'CANCELED', 'CHECKED_IN') NOT NULL DEFAULT 'CONFIRMED',
    stay_number VARCHAR(30) UNIQUE,
    CONSTRAINT fk_reservation_room FOREIGN KEY (roomnumber) REFERENCES room(roomnumber),
    CONSTRAINT fk_reservation_stay FOREIGN KEY (stay_number) REFERENCES customer(number),
    CONSTRAINT ck_reservation_dates CHECK (departure_date > arrival_date),
    INDEX idx_reservation_dates (roomnumber, status, arrival_date, departure_date)
) ENGINE = InnoDB;
