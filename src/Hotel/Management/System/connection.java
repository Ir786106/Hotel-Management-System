package Hotel.Management.System;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Compatibility adapter for screens not yet migrated to scoped Database.open() calls.
public final class connection implements AutoCloseable {
    public final Connection connection;
    public final Statement statement;

    public connection() throws SQLException {
        if (!Session.hasRole(Accounts.Role.RECEPTION) && !Session.hasRole(Accounts.Role.ADMIN)) {
            throw new SQLException("Sign in before accessing hotel data.");
        }
        connection = Database.open();
        try {
            statement = connection.createStatement();
        } catch (SQLException failure) {
            try {
                connection.close();
            } catch (SQLException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
