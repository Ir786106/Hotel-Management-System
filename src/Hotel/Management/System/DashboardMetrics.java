package Hotel.Management.System;

import java.sql.SQLException;
import java.util.OptionalInt;

record DashboardMetrics(int total, int available, int occupied, int dirtyVacant) {
    OptionalInt occupancyPercent() {
        return total == 0 ? OptionalInt.empty() : OptionalInt.of((int) Math.round(occupied * 100.0 / total));
    }

    static DashboardMetrics load() throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        String sql = """
                SELECT COUNT(*),
                    COUNT(CASE WHEN availability = 'Available' AND cleaning_status = 'Clean' AND %s THEN 1 END),
                    COUNT(CASE WHEN availability = 'Occupied' THEN 1 END),
                    COUNT(CASE WHEN availability = 'Available' AND cleaning_status = 'Dirty' THEN 1 END)
                FROM room r
                """.formatted(RoomReservations.NO_UPCOMING);
        try (var db = Database.open(); var query = db.prepareStatement(sql)) {
            query.setObject(1, java.time.LocalDate.now());
            try (var row = query.executeQuery()) {
                if (!row.next()) throw new SQLException("Room metrics were unavailable.");
                return new DashboardMetrics(row.getInt(1), row.getInt(2), row.getInt(3), row.getInt(4));
            }
        }
    }
}
