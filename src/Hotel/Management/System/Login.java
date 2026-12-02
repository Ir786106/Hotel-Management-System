package Hotel.Management.System;

import javax.swing.SwingUtilities;

public class Login extends SignInView {
    public Login() {
        super("Sign in", null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}
