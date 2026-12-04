package Hotel.Management.System;

import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

final class SignIn {
    static void submit(JFrame owner, JButton button, JLabel status, JTextField username, JPasswordField field,
                       Accounts.Role requiredRole, java.util.function.Consumer<Accounts.Role> success) {
        String name = username.getText();
        char[] password = field.getPassword();
        field.setText("");
        button.setEnabled(false);
        status.setText("Signing in…");
        new SwingWorker<Accounts.Role, Void>() {
            @Override protected Accounts.Role doInBackground() throws Exception {
                try {
                    return Accounts.authenticate(name, password, requiredRole);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override protected void done() {
                if (!owner.isDisplayable()) return;
                try {
                    Accounts.Role role = get();
                    if (role != null) {
                        Session.signIn(name, role);
                        success.accept(role);
                        owner.dispose();
                    } else {
                        status.setText("Invalid username or passphrase.");
                        field.requestFocusInWindow();
                    }
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException failure) {
                    status.setText("Database unavailable. Check your connection and retry.");
                } finally {
                    button.setEnabled(true);
                }
            }
        }.execute();
    }
}
