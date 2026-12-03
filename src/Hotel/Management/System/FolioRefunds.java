package Hotel.Management.System;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class FolioRefunds {
    private FolioRefunds() {}

    record Receipt(String reference, String stay, String room, BigDecimal amount, String currency) {
        @Override public String toString() {
            return "Room " + room + " · " + reference + " · " + currency + " " + amount.toPlainString();
        }
    }

    static List<Receipt> openReceipts() throws SQLException {
        Session.require(Accounts.Role.ADMIN);
        try (var db = Database.open(); var query = db.prepareStatement("""
                SELECT r.receipt_reference, r.stay_number, c.room, r.amount, f.currency
                FROM folio_receipt r JOIN stay_folio f ON f.stay_number = r.stay_number
                JOIN customer c ON c.number = r.stay_number
                WHERE (c.checkout_time IS NULL OR c.checkout_time = '')
                ORDER BY r.posted_at DESC, r.receipt_reference LIMIT 100
                """); var rows = query.executeQuery()) {
            List<Receipt> receipts = new ArrayList<>();
            while (rows.next()) receipts.add(new Receipt(rows.getString(1), rows.getString(2),
                    rows.getString(3), rows.getBigDecimal(4), rows.getString(5)));
            return receipts;
        }
    }

    static void record(Receipt receipt, String refundReference, String input, String reason) throws SQLException {
        var operator = Session.require(Accounts.Role.ADMIN);
        BigDecimal amount = StayOperations.amount(input);
        if (!refundReference.matches("[A-Za-z0-9._-]{1,64}") || amount.signum() == 0
                || reason.isBlank() || reason.length() > 200) {
            throw new SQLException("A valid reference, positive amount and reason are required.");
        }
        StayOperations.transaction(Accounts.Role.ADMIN, db -> {
            lockStay(db, receipt.stay());
            if (alreadyRecorded(db, receipt, refundReference, amount, reason)) return;
            BigDecimal credit = Folios.totals(db, receipt.stay(), LocalDate.now()).outstanding().negate();
            if (amount.compareTo(credit) > 0 || amount.compareTo(refundable(db, receipt)) > 0) {
                throw new SQLException("Refund exceeds the open folio credit or eligible payment amount.");
            }
            try (var post = db.prepareStatement("""
                    INSERT INTO folio_refund (refund_reference, receipt_reference, amount, authorized_by, reason)
                    VALUES (?, ?, ?, ?, ?)
                    """)) {
                post.setString(1, refundReference);
                post.setString(2, receipt.reference());
                post.setBigDecimal(3, amount);
                post.setString(4, operator.username());
                post.setString(5, reason);
                StayOperations.requireOne(post.executeUpdate());
            }
        });
    }

    private static void lockStay(Connection db, String stay) throws SQLException {
        try (var lock = db.prepareStatement("""
                SELECT number FROM customer
                WHERE number = ? AND (checkout_time IS NULL OR checkout_time = '') FOR UPDATE
                """)) {
            lock.setString(1, stay);
            try (var row = lock.executeQuery()) {
                if (!row.next()) throw new SQLException("Only an open folio credit is eligible for refund.");
            }
        }
    }

    private static boolean alreadyRecorded(Connection db, Receipt receipt, String reference,
                                           BigDecimal amount, String reason) throws SQLException {
        try (var query = db.prepareStatement("""
                SELECT f.receipt_reference, f.amount, f.reason, r.stay_number
                FROM folio_refund f JOIN folio_receipt r USING (receipt_reference) WHERE f.refund_reference = ?
                """)) {
            query.setString(1, reference);
            try (var row = query.executeQuery()) {
                if (!row.next()) return false;
                if (!receipt.reference().equals(row.getString(1)) || amount.compareTo(row.getBigDecimal(2)) != 0
                        || !reason.equals(row.getString(3)) || !receipt.stay().equals(row.getString(4))) {
                    throw new SQLException("Refund reference already belongs to another transaction.");
                }
                return true;
            }
        }
    }

    private static BigDecimal refundable(Connection db, Receipt receipt) throws SQLException {
        try (var query = db.prepareStatement("""
                SELECT r.amount - COALESCE((SELECT SUM(f.amount) FROM folio_refund f
                    WHERE f.receipt_reference = r.receipt_reference), 0)
                FROM folio_receipt r WHERE r.receipt_reference = ? AND r.stay_number = ?
                """)) {
            query.setString(1, receipt.reference());
            query.setString(2, receipt.stay());
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new SQLException("Receipt not found on the selected folio.");
                return row.getBigDecimal(1);
            }
        }
    }
}
