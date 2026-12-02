package Hotel.Management.System;

import javax.swing.SwingUtilities;

public class Login2 extends SignInView {
    public Login2() {
        super("Administration sign-in", Accounts.Role.ADMIN);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login2::new);
    }
}
