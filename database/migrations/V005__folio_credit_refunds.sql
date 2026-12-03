CREATE TABLE IF NOT EXISTS folio_refund (
    refund_reference VARCHAR(64) PRIMARY KEY,
    receipt_reference VARCHAR(80) NOT NULL,
    amount DECIMAL(14,2) NOT NULL CHECK (amount > 0),
    authorized_by VARCHAR(64) NOT NULL,
    reason VARCHAR(200) NOT NULL,
    posted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refund_receipt FOREIGN KEY (receipt_reference) REFERENCES folio_receipt(receipt_reference),
    INDEX idx_refund_receipt (receipt_reference)
) ENGINE=InnoDB;
