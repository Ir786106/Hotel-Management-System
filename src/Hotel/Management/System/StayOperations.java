package Hotel.Management.System;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

final class StayOperations {
    private static final String ACTIVE = "(checkout_time IS NULL OR checkout_time = '')";

    record Balance(String customerId, String room, String name, BigDecimal deposit, Folios.Totals folio) {
        BigDecimal pending() { return folio.outstanding(); }
    }

    static BigDecimal amount(String input) {
        BigDecimal value = new BigDecimal(input.strip()).setScale(2, RoundingMode.UNNECESSARY);
        if (value.signum() < 0 || value.precision() > 10) {
            throw new IllegalArgumentException("Enter a nonnegative amount with at most eight whole digits and two decimal places.");
        }
        return value;
    }

    static List<String> activeCustomers() throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        try (var db = Database.open();
             var query = db.prepareStatement("SELECT number FROM customer WHERE " + ACTIVE + " ORDER BY number");
             var rows = query.executeQuery()) {
            List<String> customers = new ArrayList<>();
            while (rows.next()) customers.add(rows.getString(1));
            return customers;
        }
    }

    record StayChoice(String id, String room, String guest) {
        @Override public String toString() {
            return room + " — " + guest;
        }
    }

    static List<StayChoice> activeStayChoices() throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        try (var db = Database.open();
             var query = db.prepareStatement("SELECT number, room, name FROM customer WHERE " + ACTIVE + " ORDER BY room, name");
             var rows = query.executeQuery()) {
            List<StayChoice> stays = new ArrayList<>();
            while (rows.next()) stays.add(new StayChoice(rows.getString(1), rows.getString(2), rows.getString(3)));
            return stays;
        }
    }

    static Balance balance(String customerId) throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        try (var db = Database.open()) {
            return balance(db, customerId, false);
        }
    }

    private static Balance balance(Connection db, String customerId, boolean lock) throws SQLException {
        String sql = """
                SELECT c.room, c.name, c.deposit FROM customer c
                JOIN room r ON r.roomnumber = c.room
                WHERE c.number = ? AND (c.checkout_time IS NULL OR c.checkout_time = '')
                """ + (lock ? " FOR UPDATE" : "");
        try (var query = db.prepareStatement(sql)) {
            query.setString(1, customerId);
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new SQLException("No active stay with a matching room.");
                return new Balance(customerId, row.getString(1), row.getString(2), row.getBigDecimal(3),
                        Folios.totals(db, customerId, java.time.LocalDate.now()));
            }
        }
    }

    static void recordPayment(String stay, String reference, String input) throws SQLException {
        BigDecimal amount = amount(input);
        transaction(db -> {
            balance(db, stay, true);
            Folios.pay(db, stay, reference, amount);
        });
    }

    static long checkout(Balance shown) throws SQLException {
        long[] invoice = new long[1];
        transaction(db -> {
            Balance current = balance(db, shown.customerId(), true);
            if (!current.equals(shown) || current.pending().signum() != 0) {
                throw new SQLException("Stay details changed or the balance remains unpaid.");
            }
            try (var close = db.prepareStatement("UPDATE customer SET checkout_time = ?, status = 'Checked Out' "
                    + "WHERE number = ? AND " + ACTIVE)) {
                close.setString(1, LocalDateTime.now().toString());
                close.setString(2, shown.customerId());
                requireOne(close.executeUpdate());
            }
            releaseRoom(db, current.room());
            invoice[0] = Folios.issueInvoice(db, current.customerId(), current.folio());
        });
        return invoice[0];
    }

    static void checkIn(String document, String number, String name, String gender, String country,
                        String room, String checkIn, BigDecimal deposit) throws SQLException {
        transaction(db -> {
            claimRoom(db, room);
            insertStay(db, document, number, name, gender, country, room, checkIn, deposit);
        });
    }

    static String registerWalkIn(String document, String reference, String name, String gender, String country,
                                 String room, BigDecimal deposit) throws SQLException {
        String stay = GuestProfiles.newStayNumber();
        transaction(db -> {
            claimRoom(db, room);
            insertStay(db, document, stay, name, gender, country, room, LocalDateTime.now().toString(), deposit);
            GuestProfiles.attach(db, stay, document, reference, name, country);
        });
        return stay;
    }

    static void insertStay(Connection db, String document, String number, String name, String gender,
                           String country, String room, String checkIn, BigDecimal deposit) throws SQLException {
        try (var insert = db.prepareStatement("""
                INSERT INTO customer (document, number, name, gender, country, room, checkintotime, deposit)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """)) {
            insert.setString(1, document);
            insert.setString(2, number);
            insert.setString(3, name);
            insert.setString(4, gender);
            insert.setString(5, country);
            insert.setString(6, room);
            insert.setString(7, checkIn);
            insert.setBigDecimal(8, deposit);
            requireOne(insert.executeUpdate());
        }
        Folios.open(db, number, room, deposit);
    }

    static void update(String id, String originalRoom, String room, String name, BigDecimal deposit) throws SQLException {
        transaction(db -> {
            try (var query = db.prepareStatement("SELECT room, deposit FROM customer WHERE number = ? AND " + ACTIVE + " FOR UPDATE")) {
                query.setString(1, id);
                try (var row = query.executeQuery()) {
                    if (!row.next() || !originalRoom.equals(row.getString(1))) throw new SQLException("Room changed. Reload the stay.");
                    var originalDeposit = row.getBigDecimal(2);
                    if (originalDeposit == null || originalDeposit.compareTo(deposit) != 0) {
                        throw new SQLException("Deposits are immutable. Record a payment separately.");
                    }
                }
            }
            if (!originalRoom.equals(room)) {
                claimRoom(db, room);
                releaseRoom(db, originalRoom);
            }
            try (var edit = db.prepareStatement("UPDATE customer SET room = ?, name = ? WHERE number = ?")) {
                edit.setString(1, room);
                edit.setString(2, name);
                edit.setString(3, id);
                edit.executeUpdate();
            }
        });
    }

    private static void claimRoom(Connection db, String room) throws SQLException {
        assignReservedRoom(db, room);
        try (var pending = db.prepareStatement("""
                SELECT 1 FROM room_reservation
                WHERE roomnumber = ? AND status = 'CONFIRMED' AND departure_date > ?
                LIMIT 1 FOR UPDATE
                """)) {
            pending.setString(1, room);
            pending.setObject(2, java.time.LocalDate.now());
            try (var conflict = pending.executeQuery()) {
                if (conflict.next()) throw new SQLException("Room has an upcoming reservation.");
            }
        }
    }

    static void assignReservedRoom(Connection db, String room) throws SQLException {
        try (var claim = db.prepareStatement("""
                UPDATE room SET availability = 'Occupied'
                WHERE roomnumber = ? AND availability = 'Available' AND cleaning_status = 'Clean'
                """)) {
            claim.setString(1, room);
            requireOne(claim.executeUpdate());
        }
    }

    private static void releaseRoom(Connection db, String room) throws SQLException {
        try (var release = db.prepareStatement("""
                UPDATE room SET availability = 'Available', cleaning_status = 'Dirty'
                WHERE roomnumber = ? AND availability = 'Occupied'
                """)) {
            release.setString(1, room);
            requireOne(release.executeUpdate());
        }
    }

    static void requireOne(int count) throws SQLException {
        if (count != 1) throw new SQLException("The stay or room is no longer in the expected state.");
    }

    static void transaction(Write write) throws SQLException {
        transaction(Accounts.Role.RECEPTION, write);
    }

    static void transaction(Accounts.Role role, Write write) throws SQLException {
        Session.require(role);
        try (var db = Database.open()) {
            db.setAutoCommit(false);
            try {
                write.run(db);
                db.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    db.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }

    @FunctionalInterface
    interface Write {
        void run(Connection db) throws SQLException;
    }
}
