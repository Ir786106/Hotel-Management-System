package Hotel.Management.System;

import java.math.BigDecimal;
import java.sql.SQLException;

final class DepartmentBudget {
    static void save(String department, BigDecimal amount) throws SQLException {
        Session.require(Accounts.Role.ADMIN);
        try (var db = Database.open(); var query = db.prepareStatement("""
                INSERT INTO department (department, budget) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE budget = ?
                """)) {
            query.setString(1, department);
            query.setBigDecimal(2, amount);
            query.setBigDecimal(3, amount);
            query.executeUpdate();
        }
    }
}
