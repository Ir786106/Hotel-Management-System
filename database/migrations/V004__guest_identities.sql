CREATE TABLE IF NOT EXISTS guest_profile (
    guest_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_type VARCHAR(30) NOT NULL,
    document_reference VARCHAR(30) NOT NULL,
    display_name VARCHAR(30) NOT NULL,
    country VARCHAR(30) NOT NULL,
    issuer_key VARCHAR(30) NOT NULL,
    UNIQUE KEY uq_guest_document (issuer_key, document_type, document_reference)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS guest_stay (
    stay_number VARCHAR(30) PRIMARY KEY,
    guest_id BIGINT NOT NULL,
    CONSTRAINT fk_guest_stay_record FOREIGN KEY (stay_number) REFERENCES customer(number),
    CONSTRAINT fk_guest_stay_profile FOREIGN KEY (guest_id) REFERENCES guest_profile(guest_id),
    INDEX idx_guest_stays (guest_id)
) ENGINE=InnoDB;

-- Existing identifiers are retained. Legacy identities need reliable mapping before import.
