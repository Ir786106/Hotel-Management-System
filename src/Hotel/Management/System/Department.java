package Hotel.Management.System;

import javax.swing.*;

public class Department extends JFrame {
    public Department() {
        Ui.directory(this, "Departments", "Review recorded department budgets.", () -> {
            Session.require(Accounts.Role.RECEPTION);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT department AS Department, budget AS Budget FROM department ORDER BY department LIMIT 500"); var rows = query.executeQuery()) {
                return ResultTables.read(rows);
            }
        });
    }

    public static void main(String[] args) { Splash.main(args); }
}
