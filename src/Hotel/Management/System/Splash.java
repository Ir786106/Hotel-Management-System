package Hotel.Management.System;

import javax.swing.SwingUtilities;

/** Preserves the existing executable entry point. */
public final class Splash {
    private Splash() {}

    public static void main(String[] args) {
        AppTheme.initialize();
        if (args.length != 1 || !"--startup-check".equals(args[0])) {
            SwingUtilities.invokeLater(Login::new);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            int result = 1;
            try {
                Login login = new Login();
                if (login.isShowing()) {
                    System.out.println("PASS sign-in window initialized");
                    result = 0;
                }
                login.dispose();
            } finally {
                System.exit(result);
            }
        });
    }
}
