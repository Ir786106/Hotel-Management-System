package Hotel.Management.System;

import java.sql.SQLException;

final class Session {
    record Principal(String username, Accounts.Role role) {}
    private static volatile Principal principal;

    private Session() {}

    static void signIn(String username, Accounts.Role role) {
        principal = new Principal(username.strip(), role);
    }

    static void signOut() {
        principal = null;
    }

    static Principal current() {
        return principal;
    }

    static Principal require(Accounts.Role role) throws SQLException {
        Principal current = principal;
        if (current == null || current.role() != role) {
            throw new SQLException("The operation requires an authorized session.");
        }
        return current;
    }

    static boolean hasRole(Accounts.Role role) {
        Principal current = principal;
        return current != null && current.role() == role;
    }
}
