package Hotel.Management.System;

import javax.swing.*;

public class CustomerInfo extends JFrame {
    public CustomerInfo() {
        Ui.directory(this, "Guests and stays", "Guest document numbers are masked in this list.", () -> {
            Session.require(Accounts.Role.RECEPTION);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT document AS 'Document type', CONCAT('…', RIGHT(number, 4)) AS 'Document ending', name AS 'Guest', gender AS Gender, country AS Country, room AS Room, checkintotime AS 'Check-in', checkout_time AS 'Check-out', deposit AS Deposit FROM customer"); var rows = query.executeQuery()) {
                return ResultTables.read(rows);
            }
        });
    }

    public static void main(String[] args) { Splash.main(args); }
}
