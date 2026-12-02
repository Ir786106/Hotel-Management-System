package Hotel.Management.System;

import javax.swing.SwingUtilities;

/** Preserves the existing executable entry point. */
public final class Splash {
    private Splash() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}
