package Hotel.Management.System;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;
import java.util.HashSet;

/** Additive, restartable copy of audited legacy customer column names. */
public final class LegacyCustomerMigration {
    private record Alias(String legacy, String canonical, String definition) {}

    private static final Alias[] ALIASES = {
            new Alias("docunent", "document", "VARCHAR(30)"),
            new Alias("deposite", "deposit", "DECIMAL(10,2)")
    };

    private LegacyCustomerMigration() {}

    public static void main(String[] args) throws SQLException {
        if (args.length != 1 || (!args[0].equals("--preview") && !args[0].equals("--apply"))) {
            throw new IllegalArgumentException("Use --preview or --apply against a disposable hms_legacy_test database.");
        }
        boolean apply = args[0].equals("--apply");
        try (var db = Database.open()) {
            if (!"hms_legacy_test".equals(db.getCatalog())) {
                throw new SQLException("The selected schema must be hms_legacy_test.");
            }
            migrate(db, apply);
        }
    }

    static void migrate(Connection db, boolean apply) throws SQLException {
        if (!"hms_legacy_test".equals(db.getCatalog())) {
            throw new SQLException("The selected schema must be hms_legacy_test.");
        }
        Set<String> columns = columns(db);
        if (!columns.contains("number")) throw new SQLException("Legacy customer table or primary identity column is missing.");
        for (Alias alias : ALIASES) {
            boolean canonical = columns.contains(alias.canonical());
            boolean legacy = columns.contains(alias.legacy());
            if (!canonical && !legacy) throw new SQLException("Missing required customer field: " + alias.canonical());
            if (canonical && legacy && conflicts(db, alias)) {
                throw new SQLException("Customer data contains conflicting values for " + alias.canonical() + ". Reconcile the copy first.");
            }
        }
        if (!apply) {
            System.out.println("Customer aliases passed preflight. No records changed.");
            return;
        }
        try (var statement = db.createStatement()) {
            for (Alias alias : ALIASES) {
                if (!columns.contains(alias.canonical())) {
                    statement.executeUpdate("ALTER TABLE customer ADD COLUMN " + alias.canonical() + " " + alias.definition() + " NULL");
                }
            }
        }
        db.setAutoCommit(false);
        try (var statement = db.createStatement()) {
            for (Alias alias : ALIASES) {
                if (columns.contains(alias.legacy())) {
                    statement.executeUpdate("UPDATE customer SET " + alias.canonical() + " = " + alias.legacy()
                            + " WHERE " + alias.canonical() + " IS NULL AND " + alias.legacy() + " IS NOT NULL");
                }
            }
            db.commit();
        } catch (SQLException failure) {
            try {
                db.rollback();
            } catch (SQLException rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            throw failure;
        }
        System.out.println("Canonical customer columns are populated. Original columns and row keys were retained.");
    }

    private static Set<String> columns(Connection db) throws SQLException {
        try (var query = db.prepareStatement("""
                SELECT column_name FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = 'customer'
                """); var rows = query.executeQuery()) {
            Set<String> columns = new HashSet<>();
            while (rows.next()) columns.add(rows.getString(1).toLowerCase(java.util.Locale.ROOT));
            return columns;
        }
    }

    private static boolean conflicts(Connection db, Alias alias) throws SQLException {
        String sql = "SELECT 1 FROM customer WHERE " + alias.canonical() + " IS NOT NULL AND " + alias.legacy()
                + " IS NOT NULL AND CAST(" + alias.canonical() + " AS BINARY) <> CAST(" + alias.legacy() + " AS BINARY) LIMIT 1";
        try (var query = db.prepareStatement(sql); var rows = query.executeQuery()) {
            return rows.next();
        }
    }
}
