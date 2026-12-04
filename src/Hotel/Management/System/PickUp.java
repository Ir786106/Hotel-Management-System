package Hotel.Management.System;

import javax.swing.*;

public class PickUp extends JFrame {
    public PickUp() {
        Ui.directory(this, "Transport", "Filter by car name, driver, or another displayed field.", () -> {
            Session.require(Accounts.Role.RECEPTION);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT name AS Driver, age AS Age, gender AS Gender, company AS Company, carname AS Car, available AS Availability, location AS Location, fare AS Fare FROM driver"); var rows = query.executeQuery()) {
                return ResultTables.read(rows);
            }
        });
    }

    public static void main(String[] args) { Splash.main(args); }
}
