package Hotel.Management.System;

import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

final class SignIn {
    static void submit(JFrame owner, JButton button, JTextField username, JPasswordField field,
                       Accounts.Role role, Runnable success) {
        String name = username.getText();
        char[] password = field.getPassword();
        field.setText("");
        button.setEnabled(false);
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                try {
                    return Accounts.authenticate(name, password, role);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override protected void done() {
                if (!owner.isDisplayable()) return;
                try {
                    if (get()) {
                        Session.signIn(name, role);
                        success.run();
                        owner.dispose();
                    } else {
                        JOptionPane.showMessageDialog(owner, "Invalid username or password.");
                    }
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException failure) {
                    JOptionPane.showMessageDialog(owner, "Sign-in is unavailable. Check the database configuration and retry.");
                } finally {
                    button.setEnabled(true);
                }
            }
        }.execute();
    }
}
