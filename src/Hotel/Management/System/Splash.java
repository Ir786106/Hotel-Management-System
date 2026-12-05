package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.*;

/** Preserves the existing executable entry point. */
public final class Splash {
    private Splash() {}

    public static void main(String[] args) {
        AppTheme.initialize();
        if (args.length == 1 && "--setup".equals(args[0])) {
            SwingUtilities.invokeLater(() -> LocalSetup.runWizard(null, null, () -> new Login()));
            return;
        }
        if (args.length != 1 || !"--startup-check".equals(args[0])) {
            SwingUtilities.invokeLater(Splash::showOpening);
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

    private static void showOpening() {
        var window = new JWindow();
        Branding.apply(window);
        var card = Ui.surface(new BorderLayout(12, 18));
        var heading = Ui.heading("Hotel Management System");
        heading.setIcon(Branding.mark());
        heading.setIconTextGap(12);
        card.add(heading, BorderLayout.NORTH);
        card.add(Ui.muted("Opening the staff workspace…"), BorderLayout.CENTER);
        var progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.getAccessibleContext().setAccessibleName("Opening application");
        card.add(progress, BorderLayout.SOUTH);
        window.setContentPane(card);
        window.setMinimumSize(new Dimension(460, 155));
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        var handoff = new Timer(650, event -> {
            window.dispose();
            new Login();
        });
        handoff.setRepeats(false);
        handoff.start();
    }
}
