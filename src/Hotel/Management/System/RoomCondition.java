package Hotel.Management.System;

import java.sql.SQLException;

final class RoomCondition {
    static void markClean(String room) throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        try (var db = Database.open(); var update = db.prepareStatement("""
                UPDATE room SET cleaning_status = 'Clean'
                WHERE roomnumber = ? AND availability = 'Available' AND cleaning_status = 'Dirty'
                """)) {
            update.setString(1, room);
            if (update.executeUpdate() != 1) throw new SQLException("Only a vacant dirty room can be cleaned.");
        }
    }
}
