package Hotel.Management.System;

import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

final class ResultTables {
    private ResultTables() {}

    static DefaultTableModel read(ResultSet rows) throws SQLException {
        try (rows) {
            var columns = rows.getMetaData();
            Object[] headers = new Object[columns.getColumnCount()];
            for (int index = 0; index < headers.length; index++) {
                headers[index] = columns.getColumnLabel(index + 1);
            }
            var model = new DefaultTableModel(headers, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            while (rows.next()) {
                Object[] row = new Object[headers.length];
                for (int index = 0; index < row.length; index++) {
                    row[index] = rows.getObject(index + 1);
                }
                model.addRow(row);
            }
            return model;
        }
    }
}
