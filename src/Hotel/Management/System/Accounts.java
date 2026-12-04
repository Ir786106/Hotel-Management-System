package Hotel.Management.System;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Accounts {
    enum Role { RECEPTION, ADMIN }
    static final int MIN_PASSWORD_LENGTH = 8;
    static final int MAX_PASSWORD_LENGTH = 128;
    private static final int ITERATIONS = 600_000;
    private static final byte[] UNKNOWN_SALT = new byte[16];
    private static final byte[] UNKNOWN_HASH = new byte[32];

    static Role authenticate(String username, char[] password, Role required)
            throws SQLException, GeneralSecurityException {
        try (var db = Database.open()) {
            return authenticate(db, username, password, required);
        }
    }

    static Role authenticate(Connection db, String username, char[] password, Role required)
            throws SQLException, GeneralSecurityException {
        byte[] salt = UNKNOWN_SALT;
        byte[] expected = UNKNOWN_HASH;
        Role role = null;
        try (var query = db.prepareStatement("SELECT password_salt, password_hash, role, enabled FROM app_account WHERE username = ?")) {
            query.setString(1, username.strip());
            try (var rows = query.executeQuery()) {
                if (rows.next()) {
                    salt = rows.getBytes(1);
                    expected = rows.getBytes(2);
                    if (rows.getBoolean(4)) role = Role.valueOf(rows.getString(3));
                }
            }
        }
        return matches(password, salt, expected) && (required == null || required == role) ? role : null;
    }

    static boolean matches(char[] password, byte[] salt, byte[] expected) throws GeneralSecurityException {
        byte[] actual = derive(password, salt);
        try {
            return MessageDigest.isEqual(expected, actual);
        } finally {
            Arrays.fill(actual, (byte) 0);
        }
    }

    static byte[] derive(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec parameters = new PBEKeySpec(password, salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(parameters).getEncoded();
        } finally {
            parameters.clearPassword();
        }
    }

    static boolean validNewPassword(char[] password, char[] confirmation) {
        return password != null && password.length >= MIN_PASSWORD_LENGTH
                && password.length <= MAX_PASSWORD_LENGTH && Arrays.equals(password, confirmation);
    }

    public static void main(String[] args) throws Exception {
        var console = System.console();
        if (console == null || args.length != 2 || !args[0].matches("[A-Za-z0-9_.-]{1,64}")) {
            throw new IllegalArgumentException("Use an interactive console: Accounts username ADMIN|RECEPTION");
        }
        Role role = Role.valueOf(args[1]);
        char[] password = console.readPassword("New passphrase: ");
        char[] confirmation = console.readPassword("Confirm passphrase: ");
        try {
            if (!validNewPassword(password, confirmation)) {
                throw new IllegalArgumentException("Use a matching passphrase containing 8 to 128 characters.");
            }
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = derive(password, salt);
            try (var db = Database.open(); var query = db.prepareStatement("""
                    INSERT INTO app_account (username, password_salt, password_hash, role)
                    VALUES (?, ?, ?, ?)
                    """)) {
                query.setString(1, args[0]);
                query.setBytes(2, salt);
                query.setBytes(3, hash);
                query.setString(4, role.name());
                query.executeUpdate();
                console.printf("Account enrolled.%n");
            } finally {
                Arrays.fill(hash, (byte) 0);
            }
        } finally {
            if (password != null) Arrays.fill(password, '\0');
            if (confirmation != null) Arrays.fill(confirmation, '\0');
        }
    }
}
