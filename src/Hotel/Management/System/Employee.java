package Hotel.Management.System;

import javax.swing.*;

public class Employee extends JFrame {
    public Employee() {
        Ui.directory(this, "Employees", "Staff directory with contact details.", () -> {
            Session.require(Accounts.Role.RECEPTION);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT name AS Name, age AS Age, gender AS Gender, job AS Job, phone AS Phone, email AS Email FROM employee ORDER BY name LIMIT 500"); var rows = query.executeQuery()) {
                return ResultTables.read(rows);
            }
        });
    }

    public static void main(String[] args) { Splash.main(args); }
}
