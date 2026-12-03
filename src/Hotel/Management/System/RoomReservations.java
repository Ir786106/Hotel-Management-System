package Hotel.Management.System;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class RoomReservations {
    record Booking(String reference, String room, String guest, LocalDate arrival, LocalDate departure, String status) {}

    static final String NO_UPCOMING = """
            NOT EXISTS (
                SELECT 1 FROM room_reservation future
                WHERE future.roomnumber = r.roomnumber AND future.status = 'CONFIRMED'
                  AND future.departure_date > ?
            )
            """;

    private RoomReservations() {}

    static String reserve(String room, String guest, LocalDate arrival, LocalDate departure) throws SQLException {
        String roomNumber = requiredText(room, 20);
        String guestName = requiredText(guest, 30);
        if (arrival.isBefore(LocalDate.now()) || !departure.isAfter(arrival)) {
            throw new IllegalArgumentException("Enter a future stay with departure after arrival.");
        }
        String reference = UUID.randomUUID().toString();
        StayOperations.transaction(db -> {
            try (var roomQuery = db.prepareStatement("SELECT availability FROM room WHERE roomnumber = ? FOR UPDATE")) {
                roomQuery.setString(1, roomNumber);
                try (var row = roomQuery.executeQuery()) {
                    if (!row.next() || !"Available".equals(row.getString(1))) {
                        throw new SQLException("Room is unavailable.");
                    }
                }
            }
            String overlap = """
                    SELECT 1 FROM room_reservation
                    WHERE roomnumber = ? AND status = 'CONFIRMED'
                      AND arrival_date < ? AND departure_date > ?
                    LIMIT 1 FOR UPDATE
                    """;
            try (var check = db.prepareStatement(overlap)) {
                check.setString(1, roomNumber);
                check.setObject(2, departure);
                check.setObject(3, arrival);
                try (var conflict = check.executeQuery()) {
                    if (conflict.next()) throw new SQLException("Room has a conflicting reservation.");
                }
            }
            try (var create = db.prepareStatement("""
                    INSERT INTO room_reservation (reference, roomnumber, guest_name, arrival_date, departure_date)
                    VALUES (?, ?, ?, ?, ?)
                    """)) {
                create.setString(1, reference);
                create.setString(2, roomNumber);
                create.setString(3, guestName);
                create.setObject(4, arrival);
                create.setObject(5, departure);
                StayOperations.requireOne(create.executeUpdate());
            }
        });
        return reference;
    }

    static void cancel(String reference) throws SQLException {
        StayOperations.transaction(db -> {
            try (var cancel = db.prepareStatement("""
                    UPDATE room_reservation SET status = 'CANCELED'
                    WHERE reference = ? AND status = 'CONFIRMED'
                    """)) {
                cancel.setString(1, reference);
                StayOperations.requireOne(cancel.executeUpdate());
            }
        });
    }

    static void checkIn(String reference, String document, String documentNumber, String gender, String country, BigDecimal deposit)
            throws SQLException {
        String documentType = requiredText(document, 30);
        String guestGender = requiredText(gender, 30);
        String guestCountry = requiredText(country, 30);
        String stay = GuestProfiles.newStayNumber();
        StayOperations.transaction(db -> {
            Booking booking = find(db, reference);
            LocalDate today = LocalDate.now();
            if (!"CONFIRMED".equals(booking.status()) || today.isBefore(booking.arrival())
                    || !today.isBefore(booking.departure())) {
                throw new SQLException("Reservation is not eligible for check-in today.");
            }
            StayOperations.assignReservedRoom(db, booking.room());
            try (var update = db.prepareStatement("""
                    UPDATE room_reservation SET status = 'CHECKED_IN', stay_number = ?
                    WHERE reference = ? AND status = 'CONFIRMED'
                    """)) {
                StayOperations.insertStay(db, documentType, stay, booking.guest(), guestGender, guestCountry,
                        booking.room(), java.time.LocalDateTime.now().toString(), deposit);
                GuestProfiles.attach(db, stay, documentType, documentNumber, booking.guest(), guestCountry);
                update.setString(1, stay);
                update.setString(2, reference);
                StayOperations.requireOne(update.executeUpdate());
            }
        });
    }

    static List<Booking> list() throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        try (var db = Database.open(); var query = db.prepareStatement("""
                SELECT reference, roomnumber, guest_name, arrival_date, departure_date, status
                FROM room_reservation ORDER BY arrival_date DESC, roomnumber LIMIT 500
                """); var rows = query.executeQuery()) {
            var bookings = new ArrayList<Booking>();
            while (rows.next()) bookings.add(read(rows));
            return bookings;
        }
    }

    private static Booking find(Connection db, String reference) throws SQLException {
        try (var query = db.prepareStatement("""
                SELECT reference, roomnumber, guest_name, arrival_date, departure_date, status
                FROM room_reservation WHERE reference = ?
                """)) {
            query.setString(1, reference);
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new SQLException("Reservation was not found.");
                return read(row);
            }
        }
    }

    private static Booking read(java.sql.ResultSet row) throws SQLException {
        return new Booking(row.getString(1), row.getString(2), row.getString(3),
                row.getObject(4, LocalDate.class), row.getObject(5, LocalDate.class), row.getString(6));
    }

    private static String requiredText(String value, int limit) {
        String result = value.strip();
        if (result.isEmpty() || result.length() > limit) throw new IllegalArgumentException("Enter all required fields within their length limits.");
        return result;
    }
}
