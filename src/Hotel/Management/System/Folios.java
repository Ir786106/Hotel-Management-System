package Hotel.Management.System;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

final class Folios {
    private Folios() {}

    record Totals(String currency, LocalDate firstNight, BigDecimal rate, long nights,
                  BigDecimal charges, BigDecimal receipts) {
        BigDecimal outstanding() { return charges.subtract(receipts); }
    }

    static void open(Connection db, String stay, String room, BigDecimal deposit) throws SQLException {
        String currency = System.getenv().getOrDefault("HMS_CURRENCY", "USD");
        if (!currency.matches("[A-Z]{3}")) throw new SQLException("Configure a three-letter folio currency.");
        if (deposit == null || deposit.signum() < 0) throw new SQLException("Invalid opening deposit.");
        try (var query = db.prepareStatement("""
                INSERT INTO stay_folio (stay_number, currency, first_night, nightly_rate)
                SELECT ?, ?, ?, price FROM room WHERE roomnumber = ? AND price >= 0
                """)) {
            query.setString(1, stay);
            query.setString(2, currency);
            query.setObject(3, LocalDate.now());
            query.setString(4, room);
            StayOperations.requireOne(query.executeUpdate());
        }
        if (deposit.signum() > 0) receipt(db, stay, "deposit:" + stay, "DEPOSIT", deposit);
    }

    static Totals totals(Connection db, String stay, LocalDate businessDate) throws SQLException {
        try (var query = db.prepareStatement("""
                SELECT f.currency, f.first_night, f.nightly_rate,
                  COALESCE((SELECT SUM(amount) FROM folio_receipt WHERE stay_number = f.stay_number), 0)
                    - COALESCE((SELECT SUM(x.amount) FROM folio_refund x JOIN folio_receipt r USING (receipt_reference)
                                WHERE r.stay_number = f.stay_number), 0)
                FROM stay_folio f WHERE f.stay_number = ?
                """)) {
            query.setString(1, stay);
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new SQLException("This legacy stay requires financial reconciliation.");
                var first = row.getObject(2, LocalDate.class);
                var rate = row.getBigDecimal(3);
                long nights = nights(first, businessDate);
                return new Totals(row.getString(1), first, rate, nights, rate.multiply(BigDecimal.valueOf(nights)), row.getBigDecimal(4));
            }
        }
    }

    static long nights(LocalDate first, LocalDate through) throws SQLException {
        long days = ChronoUnit.DAYS.between(first, through);
        if (days < 0 || days > 3650) throw new SQLException("Stay dates require financial reconciliation.");
        return Math.max(1, days);
    }

    static void pay(Connection db, String stay, String reference, BigDecimal amount) throws SQLException {
        if (reference == null || !reference.matches("[A-Za-z0-9._-]{1,64}") || amount == null || amount.signum() <= 0) {
            throw new SQLException("Enter a positive payment and a valid receipt reference.");
        }
        String key = "payment:" + reference;
        try (var query = db.prepareStatement("SELECT stay_number, amount FROM folio_receipt WHERE receipt_reference = ?")) {
            query.setString(1, key);
            try (var existing = query.executeQuery()) {
                if (existing.next()) {
                    if (stay.equals(existing.getString(1)) && amount.compareTo(existing.getBigDecimal(2)) == 0) return;
                    throw new SQLException("Receipt reference already belongs to another payment.");
                }
            }
        }
        if (amount.compareTo(totals(db, stay, LocalDate.now()).outstanding()) > 0) {
            throw new SQLException("Payment exceeds the outstanding balance.");
        }
        receipt(db, stay, key, "PAYMENT", amount);
    }

    private static void receipt(Connection db, String stay, String reference, String kind, BigDecimal amount)
            throws SQLException {
        try (var post = db.prepareStatement("""
                INSERT INTO folio_receipt (receipt_reference, stay_number, kind, amount) VALUES (?, ?, ?, ?)
                """)) {
            post.setString(1, reference);
            post.setString(2, stay);
            post.setString(3, kind);
            post.setBigDecimal(4, amount);
            StayOperations.requireOne(post.executeUpdate());
        }
    }

    static long issueInvoice(Connection db, String stay, Totals totals) throws SQLException {
        long number;
        try (var issue = db.prepareStatement("""
                INSERT INTO stay_invoice (stay_number, currency, total) VALUES (?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS)) {
            issue.setString(1, stay);
            issue.setString(2, totals.currency());
            issue.setBigDecimal(3, totals.charges());
            StayOperations.requireOne(issue.executeUpdate());
            try (var keys = issue.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Invoice number unavailable.");
                number = keys.getLong(1);
            }
        }
        try (var line = db.prepareStatement("INSERT INTO invoice_night (invoice_number, service_date, amount) VALUES (?, ?, ?)")) {
            for (long index = 0; index < totals.nights(); index++) {
                line.setLong(1, number);
                line.setObject(2, totals.firstNight().plusDays(index));
                line.setBigDecimal(3, totals.rate());
                line.addBatch();
            }
            line.executeBatch();
        }
        return number;
    }
}
