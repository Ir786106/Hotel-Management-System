package Hotel.Management.System;

import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

final class RoomSearch {
    private RoomSearch() {}

    static DefaultTableModel emptyModel() {
        return new DefaultTableModel(new String[]{"Room", "Availability", "Condition", "Price", "Bed type"}, 0) {
            @Override public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static DefaultTableModel find(String bedType, boolean available) throws SQLException {
        Session.require(Accounts.Role.RECEPTION);
        var model = emptyModel();
        String sql = """
                SELECT roomnumber, availability, cleaning_status, price, bed_type
                FROM room r
                WHERE (? IS NULL OR bed_type = ?)
                  AND (? = FALSE OR (availability = 'Available' AND cleaning_status = 'Clean' AND %s))
                ORDER BY roomnumber LIMIT 500
                """.formatted(RoomReservations.NO_UPCOMING);
        try (var connection = Database.open(); var query = connection.prepareStatement(sql)) {
            query.setString(1, bedType);
            query.setString(2, bedType);
            query.setBoolean(3, available);
            query.setObject(4, java.time.LocalDate.now());
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    model.addRow(new Object[]{rows.getString(1), rows.getString(2), rows.getString(3),
                            rows.getBigDecimal(4), rows.getString(5)});
                }
            }
        }
        return model;
    }
}
