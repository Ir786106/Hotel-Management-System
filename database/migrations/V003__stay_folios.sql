CREATE TABLE IF NOT EXISTS stay_folio (
    stay_number VARCHAR(30) PRIMARY KEY,
    currency CHAR(3) NOT NULL,
    first_night DATE NOT NULL,
    nightly_rate DECIMAL(10,2) NOT NULL CHECK (nightly_rate >= 0),
    CONSTRAINT fk_folio_stay FOREIGN KEY (stay_number) REFERENCES customer(number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS folio_receipt (
    receipt_reference VARCHAR(80) PRIMARY KEY,
    stay_number VARCHAR(30) NOT NULL,
    kind ENUM('DEPOSIT', 'PAYMENT') NOT NULL,
    amount DECIMAL(14,2) NOT NULL CHECK (amount > 0),
    posted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_receipt_folio FOREIGN KEY (stay_number) REFERENCES stay_folio(stay_number),
    INDEX idx_receipt_stay (stay_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS stay_invoice (
    invoice_number BIGINT AUTO_INCREMENT PRIMARY KEY,
    stay_number VARCHAR(30) NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL,
    total DECIMAL(14,2) NOT NULL CHECK (total >= 0),
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_invoice_folio FOREIGN KEY (stay_number) REFERENCES stay_folio(stay_number)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS invoice_night (
    invoice_number BIGINT NOT NULL,
    service_date DATE NOT NULL,
    amount DECIMAL(10,2) NOT NULL CHECK (amount >= 0),
    PRIMARY KEY (invoice_number, service_date),
    CONSTRAINT fk_night_invoice FOREIGN KEY (invoice_number) REFERENCES stay_invoice(invoice_number)
) ENGINE=InnoDB;

-- Historical stays intentionally receive no inferred opening rates or payments.
