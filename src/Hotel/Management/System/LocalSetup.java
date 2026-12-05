package Hotel.Management.System;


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
    static final String RUNTIME_URL = URL + "hotelMS" + TLS;
    private static final String RUNTIME = "'hms_app'@'127.0.0.1'";
    private static final Set<String> TABLES = Set.of("room", "customer", "employee", "driver",
            "department", "app_account", "room_reservation", "stay_folio", "folio_receipt",
            "stay_invoice", "invoice_night", "guest_profile", "guest_stay", "folio_refund");

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && "--check".equals(args[0])) {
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
            runWizard(null, args.length == 0 ? null : Path.of(args[0]), () -> new Login());
        });
    }

    static void runWizard(java.awt.Window owner, Path root, Runnable completed) {
        var dialog = new JDialog(owner, "Hotel Management System — Database setup",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        Branding.apply(dialog);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        var fields = new JPasswordField[6];
        String[] labels = {"MySQL root password", "hms_app password", "hotel-admin passphrase",
                "Confirm administrator passphrase", "front-desk passphrase", "Confirm receptionist passphrase"};
        var form = new Ui.Fields();
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new JPasswordField(22);
            form.addRow(labels[i], fields[i]);
        }
        var reveal = new JCheckBox("Show credentials");
        char echo = fields[0].getEchoChar();
        reveal.addActionListener(event -> {
            for (var field : fields) field.setEchoChar(reveal.isSelected() ? (char) 0 : echo);
        });
        var status = Ui.muted(" ");
        status.setPreferredSize(new java.awt.Dimension(300, 44));
        status.getAccessibleContext().setAccessibleName("Database setup result");
        form.addRow("Visibility", reveal);
        form.addRow("Status", status);
        var submit = new JButton("Validate and set up");
        Ui.primary(submit);
        var cancel = new JButton("Close");
        cancel.addActionListener(event -> dialog.dispose());
        form.actions(submit, cancel);
        var page = Ui.surface(new java.awt.BorderLayout(0, Ui.GAP));
        var header = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        header.setOpaque(false);
        var title = Ui.heading("Database setup");
        title.setIcon(Branding.mark());
        title.setIconTextGap(10);
        header.add(title);
        header.add(Ui.muted("Local MySQL · 127.0.0.1:3307 · hotelMS"));
        header.add(Ui.muted("Runtime password: 8+ characters. Staff passphrases: 8–128 characters."));
        header.add(Ui.muted("For existing accounts, enter their current passwords."));
        page.add(header, java.awt.BorderLayout.NORTH);
        page.add(Ui.scroll(form), java.awt.BorderLayout.CENTER);
        dialog.setContentPane(page);
        dialog.setMinimumSize(new java.awt.Dimension(540, 460));
        var bounds = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        dialog.setSize(Math.min(735, bounds.width), Math.min(575, bounds.height));
        dialog.setLocationRelativeTo(owner);
        dialog.getRootPane().setDefaultButton(submit);
        submit.addActionListener(event -> {
            var secrets = new char[fields.length][];
            for (int i = 0; i < fields.length; i++) secrets[i] = fields[i].getPassword();
            try {
                validateSetup(secrets);
            } catch (IllegalArgumentException invalid) {
                clear(secrets);
                status.setText(invalid.getMessage());
                return;
            }
            for (var field : fields) {
                field.setText("");
                field.setEnabled(false);
                field.setEchoChar(echo);
            }
            reveal.setSelected(false);
            reveal.setEnabled(false);
            submit.setEnabled(false);
            cancel.setEnabled(false);
            dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            status.setText("Verifying MySQL and staff accounts…");
            new SwingWorker<String, Void>() {
                @Override protected String doInBackground() throws Exception {
                    try {
                        String message = provision(root, secrets);
                        Database.useLocalAccount(secrets[1]);
                        return message;
                    } finally {
                        clear(secrets);
                    }
                }
                @Override protected void done() {
                    try {
                        get();
                        dialog.dispose();
                        completed.run();
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        status.setText("Setup interrupted. Try again.");
                    } catch (java.util.concurrent.ExecutionException failure) {
                        status.setText(setupError(failure.getCause()));
                    } finally {
                        if (dialog.isDisplayable()) {
                            for (var field : fields) field.setEnabled(true);
                            reveal.setEnabled(true);
                            submit.setEnabled(true);
                            cancel.setEnabled(true);
                            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                            fields[0].requestFocusInWindow();
                        }
                    }
                }
            }.execute();
        });
        dialog.setVisible(true);
    }

    static void showConnection(JFrame owner, JLabel status) {
        var existing = new JButton("Connect an existing database");
        var setup = new JButton("Set up local database");
        var dialog = new JDialog(owner, "Hotel database", true);
        Branding.apply(dialog);
        var card = Ui.surface(new java.awt.GridLayout(0, 1, 0, 12));
        card.add(Ui.heading("Connect your hotel database"));
        card.add(Ui.muted("Use the existing hms_app account or initialize a local MySQL database."));
        card.add(existing);
        card.add(setup);
        dialog.setContentPane(card);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setup.addActionListener(event -> {
            dialog.dispose();
            runWizard(owner, null, () -> status.setText("Database ready. Sign in with your staff account."));
        });
        existing.addActionListener(event -> {
            dialog.dispose();
            var input = new JPasswordField(22);
            var caption = new JLabel("MySQL hms_app password");
            caption.setLabelFor(input);
            if (JOptionPane.showConfirmDialog(owner, new Object[]{caption, input}, "Connect to local MySQL",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            char[] password = input.getPassword();
            input.setText("");
            status.setText("Checking database connection…");
            Ui.work(owner, () -> {
                try (var runtime = connect("hotelMS", "hms_app", password)) {
                    verifyServer(runtime);
                    verifyTables(runtime);
                    verifyRuntime(runtime);
                    Database.useLocalAccount(password);
                    return true;
                } finally {
                    Arrays.fill(password, '\0');
                }
            }, ready -> status.setText("Database connected. Enter your staff credentials."),
                    () -> status.setText("Database connection failed. Check MySQL and the runtime password."), () -> {});
        });
        dialog.setVisible(true);
    }

    private static void clear(char[][] secrets) {
        for (var secret : secrets) Arrays.fill(secret, '\0');
    }

    private static String setupError(Throwable error) {
        if (error instanceof SQLException sql) {
            return switch (sql.getErrorCode()) {
                case 1045 -> "Access denied. Check the MySQL passwords.";
                case 1819 -> "MySQL rejected the password under its server policy.";
                default -> "Database setup failed (MySQL code " + sql.getErrorCode() + ").";
            };
        }
        if (error instanceof IllegalStateException) return "<html>" + error.getMessage() + "</html>";
        return "Setup failed. Verify the database and the packaged schema.";
    }

    private static void validateSetup(char[][] secrets) {
        if (secrets[0].length == 0) throw new IllegalArgumentException("Enter your current MySQL root password.");
        if (!validRuntimePassword(secrets[1])) {
            throw new IllegalArgumentException("hms_app requires at least 8 characters.");
        }
        if (!Accounts.validNewPassword(secrets[2], secrets[3])) {
            throw new IllegalArgumentException("<html>Administrator passphrases must match<br>and use 8–128 characters.</html>");
        }
        if (!Accounts.validNewPassword(secrets[4], secrets[5])) {
            throw new IllegalArgumentException("<html>Reception passphrases must match<br>and use 8–128 characters.</html>");
        }
        if (Arrays.equals(secrets[2], secrets[4]) || Arrays.equals(secrets[0], secrets[1])
                || Arrays.equals(secrets[1], secrets[2]) || Arrays.equals(secrets[1], secrets[4])) {
            throw new IllegalArgumentException("<html>Use separate passwords for the<br>database and staff accounts.</html>");
        }
    }

    static boolean validRuntimePassword(char[] password) {
        return password != null && password.length >= Accounts.MIN_PASSWORD_LENGTH;
    }

    private static void applySchema(java.sql.Statement statement, Path root) throws Exception {
        if (root != null) {
            applySql(statement, Files.readString(root.resolve("My SQL.sql")));
            try (var migrations = Files.list(root.resolve("database/migrations"))) {
                for (var file : migrations.filter(path -> path.getFileName().toString()
                        .matches("V[0-9]+__.*\\.sql")).sorted().toList()) {
                    applySql(statement, Files.readString(file));
                }
            }
            return;
        }
        for (String name : java.util.List.of("My SQL.sql", "database/migrations/V001__account_hashes.sql",
                "database/migrations/V002__dated_reservations.sql", "database/migrations/V003__stay_folios.sql",
                "database/migrations/V004__guest_identities.sql", "database/migrations/V005__folio_credit_refunds.sql")) {
            try (var stream = LocalSetup.class.getClassLoader().getResourceAsStream(name)) {
                if (stream == null) throw new IllegalStateException("Missing setup resource: " + name);
                applySql(statement, new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            }
        }
    }

    private static String provision(Path root, char[][] secrets) throws Exception {
        try (var db = connect("", "root", secrets[0]); var statement = db.createStatement()) {
            verifyServer(db);
            try (var result = statement.executeQuery("SELECT GET_LOCK('hotelMS.local-setup', 5)")) {
                if (!result.next() || result.getInt(1) != 1) throw new IllegalStateException("Another setup is running.");
            }
            if (tableNames(db).isEmpty()) {
                applySchema(statement, root);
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

    private static void applySql(java.sql.Statement statement, String contents) throws Exception {
        // The bundled scripts use plain DDL with no routines or semicolons inside literals.
        String sql = contents.replaceAll("(?m)--[^\\r\\n]*", "");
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
