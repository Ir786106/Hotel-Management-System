package Hotel.Management.System;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

final class GuestProfiles {
    private GuestProfiles() {}

    static String newStayNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 30);
    }

    static void attach(Connection db, String stay, String document, String reference, String name, String country)
            throws SQLException {
        String type = identity(document);
        String id = identity(reference);
        String issuer = identity(country);
        try (var insert = db.prepareStatement("""
                INSERT INTO guest_profile (document_type, document_reference, display_name, country, issuer_key) VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE guest_id = guest_id
                """)) {
            insert.setString(1, type);
            insert.setString(2, id);
            insert.setString(3, name);
            insert.setString(4, country);
            insert.setString(5, issuer);
            insert.executeUpdate();
        }
        try (var link = db.prepareStatement("""
                INSERT INTO guest_stay (stay_number, guest_id)
                SELECT ?, guest_id FROM guest_profile WHERE document_type = ? AND document_reference = ? AND issuer_key = ?
                """)) {
            link.setString(1, stay);
            link.setString(2, type);
            link.setString(3, id);
            link.setString(4, issuer);
            StayOperations.requireOne(link.executeUpdate());
        }
    }

    private static String identity(String input) throws SQLException {
        if (input == null) throw new SQLException("Guest identity is required.");
        String key = input.strip().toUpperCase(Locale.ROOT);
        if (key.isEmpty() || key.length() > 30) throw new SQLException("Guest identity must contain 1 to 30 characters.");
        return key;
    }
}
