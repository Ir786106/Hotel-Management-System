package Hotel.Management.System;

import java.awt.GridLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;

final class LocalSetup {
    private static final String URL = "jdbc:mysql://127.0.0.1:3307/";
    private static final String TLS = "?sslMode=REQUIRED&connectTimeout=4000&socketTimeout=15000";
    private static final String RUNTIME = "'hms_app'@'127.0.0.1'";
    private static final Set<String> TABLES = Set.of("room", "customer", "employee", "driver",
            "department", "app_account", "room_reservation", "stay_folio", "folio_receipt",
            "stay_invoice", "invoice_night", "guest_profile", "guest_stay", "folio_refund");

    public static void main(String[] args) throws Exception {
        if ("--check".equals(args[0])) {
            try (var db = Database.open()) {
                verifyServer(db);
                verifyTables(db);
                verifyRuntime(db);
                System.out.println("MySQL 8.4 JDBC connection and required tables verified.");
            } catch (Exception failure) {
                System.err.println(failure instanceof SQLException sql
                        ? "JDBC check failed (SQLState " + sql.getSQLState() + ")." : failure.getMessage());
                System.exit(1);
            }
            return;
        }
        SwingUtilities.invokeLater(() -> {
            AppTheme.initialize();
            runWizard(Path.of(args[0]));
        });
    }

    private static void runWizard(Path root) {
        var rootPassword = new JPasswordField();
        var runtime = new JPasswordField();
        var admin = new JPasswordField();
        var adminConfirm = new JPasswordField();
        var reception = new JPasswordField();
        var receptionConfirm = new JPasswordField();
        var fields = new JPasswordField[]{rootPassword, runtime, admin, adminConfirm, reception, receptionConfirm};
        String[] labels = {"MySQL root password", "hms_app password", "hotel-admin passphrase",
                "Repeat hotel-admin passphrase", "front-desk passphrase", "Repeat front-desk passphrase"};
        var panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Server and database"));
        panel.add(new JLabel("127.0.0.1:3307 / hotelMS"));
        for (int i = 0; i < fields.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        char echo = rootPassword.getEchoChar();
        var show = new JCheckBox("Show passwords");
        show.addActionListener(event -> {
            for (var field : fields) field.setEchoChar(show.isSelected() ? (char) 0 : echo);
        });
        panel.add(show);
        panel.add(new JLabel("Existing account passwords are retained."));
        if (JOptionPane.showConfirmDialog(null, panel, "Authorize local hotel setup",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        char[][] secrets = new char[fields.length][];
        for (int i = 0; i < fields.length; i++) {
            secrets[i] = fields[i].getPassword();
            fields[i].setText("");
        }
        try {
            if (secrets[0].length == 0 || secrets[1].length < 20) {
                throw new IllegalArgumentException("Enter the root password and a runtime password of at least 20 characters.");
            }
            validate(secrets[2], secrets[3]);
            validate(secrets[4], secrets[5]);
            if (Arrays.equals(secrets[2], secrets[4]) || Arrays.equals(secrets[0], secrets[1])
                    || Arrays.equals(secrets[1], secrets[2]) || Arrays.equals(secrets[1], secrets[4])) {
                throw new IllegalArgumentException("Use separate passwords for the database and application accounts.");
            }
            String result = provision(root, secrets);
            JOptionPane.showMessageDialog(null, result);
        } catch (SQLException failure) {
            JOptionPane.showMessageDialog(null, "Database operation failed (SQLState "
                    + failure.getSQLState() + ", code " + failure.getErrorCode() + "). Check credentials and schema state.",
                    "Setup incomplete", JOptionPane.ERROR_MESSAGE);
        } catch (Exception failure) {
            JOptionPane.showMessageDialog(null, failure.getMessage(), "Setup incomplete", JOptionPane.ERROR_MESSAGE);
        } finally {
            for (var secret : secrets) Arrays.fill(secret, '\0');
        }
    }

    private static void validate(char[] pass, char[] confirmation) {
        if (pass.length < 15 || pass.length > 128 || !Arrays.equals(pass, confirmation)) {
            throw new IllegalArgumentException("Application passphrases must match and contain 15 to 128 characters.");
        }
    }

    private static String provision(Path root, char[][] secrets) throws Exception {
        try (var db = connect("", "root", secrets[0]); var statement = db.createStatement()) {
            verifyServer(db);
            try (var result = statement.executeQuery("SELECT GET_LOCK('hotelMS.local-setup', 5)")) {
                if (!result.next() || result.getInt(1) != 1) throw new IllegalStateException("Another setup is running.");
            }
            if (tableNames(db).isEmpty()) {
                applySql(statement, root.resolve("My SQL.sql"));
                try (var migrations = Files.list(root.resolve("database/migrations"))) {
                    for (var file : migrations.filter(path -> path.getFileName().toString()
                            .matches("V[0-9]+__.*\\.sql")).sorted().toList()) {
                        applySql(statement, file);
                    }
                }
            }
            verifyTables(db);
            statement.execute("USE hotelMS");
            boolean runtimeExists;
            try (var found = statement.executeQuery(
                    "SELECT 1 FROM mysql.user WHERE User='hms_app' AND Host='127.0.0.1'")) {
                runtimeExists = found.next();
            }
            if (!runtimeExists) {
                try (var create = db.prepareStatement("CREATE USER " + RUNTIME + " IDENTIFIED BY ? REQUIRE SSL")) {
                    create.setString(1, new String(secrets[1]));
                    create.execute();
                }
                statement.execute("GRANT SELECT ON hotelMS.* TO " + RUNTIME);
                for (String table : TABLES) {
                    if (!"app_account".equals(table)) statement.execute("GRANT INSERT ON hotelMS." + table + " TO " + RUNTIME);
                }
                for (String table : Set.of("room", "customer", "department", "driver", "guest_profile", "room_reservation")) {
                    statement.execute("GRANT UPDATE ON hotelMS." + table + " TO " + RUNTIME);
                }
            }
            try (var runtime = connect("hotelMS", "hms_app", secrets[1])) {
                verifyServer(runtime);
                verifyTables(runtime);
                verifyRuntime(runtime);
                db.setAutoCommit(false);
                enroll(db, "hotel-admin", Accounts.Role.ADMIN, secrets[2]);
                enroll(db, "front-desk", Accounts.Role.RECEPTION, secrets[4]);
                db.commit();
                verifyLogin(runtime, "hotel-admin", secrets[2], Accounts.Role.ADMIN, Accounts.Role.RECEPTION);
                verifyLogin(runtime, "front-desk", secrets[4], Accounts.Role.RECEPTION, Accounts.Role.ADMIN);
                return "JDBC, required tables, both account logins, wrong-password rejection and role checks passed. "
                        + "Start the application with the Windows launcher.";
            }
        }
    }

    private static Connection connect(String schema, String user, char[] password) throws SQLException {
        var props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", new String(password));
        return DriverManager.getConnection(URL + schema + TLS, props);
    }

    private static void verifyServer(Connection db) throws SQLException {
        try (var statement = db.createStatement();
             var result = statement.executeQuery("SELECT VERSION(), @@port, @@datadir, @@bind_address")) {
            if (!result.next() || !result.getString(1).matches("8\\.4\\.[0-9]+(?:-[A-Za-z0-9.-]+)?")
                    || result.getInt(2) != 3307 || result.getString(3).toLowerCase(java.util.Locale.ROOT).contains("xampp")
                    || !Set.of("127.0.0.1", "localhost", "::1").contains(result.getString(4))) {
                throw new IllegalStateException("Expected MySQL 8.4 on port 3307 with a separate data directory and loopback binding.");
            }
        }
    }

    private static Set<String> tableNames(Connection db) throws SQLException {
        var names = new TreeSet<String>();
        try (var query = db.createStatement(); var rows = query.executeQuery(
                "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'hotelMS' AND TABLE_TYPE='BASE TABLE'")) {
            while (rows.next()) names.add(rows.getString(1));
        }
        return names;
    }

    private static void verifyTables(Connection db) throws SQLException {
        var missing = new TreeSet<>(TABLES);
        missing.removeAll(tableNames(db));
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Partial or legacy hotel schema. Back up and review missing tables: " + missing);
        }
    }

    private static void verifyRuntime(Connection db) throws SQLException {
        try (var query = db.createStatement(); var rows = query.executeQuery("SELECT CURRENT_USER()")) {
            if (!rows.next() || !"hms_app@127.0.0.1".equals(rows.getString(1))) {
                throw new IllegalStateException("The connection did not select the dedicated loopback runtime account.");
            }
        }
    }

    private static void verifyLogin(Connection db, String username, char[] password,
                                    Accounts.Role expected, Accounts.Role denied) throws Exception {
        if (Accounts.authenticate(db, username, password, expected) != expected
                || Accounts.authenticate(db, username, password, denied) != null
                || Accounts.authenticate(db, username, new char[0], expected) != null) {
            throw new IllegalStateException("Login verification failed for " + username
                    + ". If the account already existed, enter its current passphrase.");
        }
    }

    private static void applySql(java.sql.Statement statement, Path file) throws Exception {
        // The bundled scripts use plain DDL with no routines or semicolons inside literals.
        String sql = Files.readString(file).replaceAll("(?m)--[^\\r\\n]*", "");
        for (String command : sql.split(";")) {
            if (!command.isBlank()) statement.execute(command);
        }
    }

    private static boolean enroll(Connection db, String username, Accounts.Role role, char[] password) throws Exception {
        try (var query = db.prepareStatement("SELECT role, enabled FROM app_account WHERE username = ?")) {
            query.setString(1, username);
            try (var found = query.executeQuery()) {
                if (found.next()) {
                    if (!role.name().equals(found.getString(1)) || !found.getBoolean(2)) {
                        throw new IllegalStateException("Existing account needs review: " + username);
                    }
                    return false;
                }
            }
        }
        if (role == Accounts.Role.ADMIN) {
            try (var query = db.createStatement();
                 var rows = query.executeQuery("SELECT 1 FROM app_account WHERE role='ADMIN' LIMIT 1")) {
                if (rows.next()) throw new IllegalStateException("An administrator already exists. Use authorized enrollment.");
            }
        }
        var salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var hash = Accounts.derive(password, salt);
        try (var insert = db.prepareStatement(
                "INSERT INTO app_account (username, password_salt, password_hash, role) VALUES (?, ?, ?, ?)")) {
            insert.setString(1, username);
            insert.setBytes(2, salt);
            insert.setBytes(3, hash);
            insert.setString(4, role.name());
            insert.executeUpdate();
            return true;
        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }
}
