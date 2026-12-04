package Hotel.Management.System;

import javax.swing.*;

public class ManagerInfo extends JFrame {
    public ManagerInfo() {
        Ui.directory(this, "Managers", "Staff assigned the manager role.", () -> {
            Session.require(Accounts.Role.RECEPTION);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT name AS Name, age AS Age, gender AS Gender, job AS Job, phone AS Phone, email AS Email FROM employee WHERE job = 'Manager' ORDER BY name LIMIT 500"); var rows = query.executeQuery()) {
                return ResultTables.read(rows);
            }
        });
    }

    public static void main(String[] args) { Splash.main(args); }
}
