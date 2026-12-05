package Hotel.Management.System;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

class SignInView extends JFrame {
    SignInView(String heading, Accounts.Role requiredRole) {
        super("Hotel Management System — " + heading);
        AppTheme.initialize();
        Branding.apply(this);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel page = new JPanel(new GridBagLayout());
        JPanel card = Ui.surface(new GridBagLayout());
        GridBagConstraints layout = new GridBagConstraints();
        layout.gridx = 0;
        layout.weightx = 1;
        layout.fill = GridBagConstraints.HORIZONTAL;
        layout.insets = new Insets(4, 0, 4, 0);
        JLabel brand = new JLabel("Hotel Management System", Branding.mark(), SwingConstants.LEADING);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 15f));
        card.add(brand, layout);
        JLabel title = Ui.heading(heading);
        card.add(title, layout);
        card.add(Ui.muted("Enter your staff credentials."), layout);

        JTextField username = new JTextField(24);
        JPasswordField password = new JPasswordField(24);
        addField(card, layout, "Username", username, 'U');
        addField(card, layout, "Passphrase", password, 'P');
        char echo = password.getEchoChar();
        JCheckBox show = new JCheckBox("Show passphrase");
        show.setOpaque(false);
        show.addActionListener(event -> password.setEchoChar(show.isSelected() ? (char) 0 : echo));
        card.add(show, layout);
        JLabel status = Ui.muted(" ");
        status.setPreferredSize(new Dimension(365, 26));
        card.add(status, layout);

        JButton submit = new JButton("Sign in");
        Ui.primary(submit);
        JButton cancel = new JButton(requiredRole == null ? "Close" : "Back");
        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints action = new GridBagConstraints();
        action.weightx = 1;
        action.fill = GridBagConstraints.HORIZONTAL;
        action.insets = new Insets(0, 3, 0, 3);
        actions.add(submit, action);
        actions.add(cancel, action);
        layout.insets = new Insets(12, 0, 0, 0);
        card.add(actions, layout);
        String version = java.util.Objects.requireNonNullElse(
                Branding.class.getPackage().getImplementationVersion(), "Development build");
        JPanel preferences = new JPanel(new java.awt.BorderLayout());
        preferences.setOpaque(false);
        preferences.add(Ui.muted(version), java.awt.BorderLayout.WEST);
        preferences.add(AppTheme.toggle(), java.awt.BorderLayout.EAST);
        card.add(preferences, layout);
        if (requiredRole == null) {
            var database = new JButton("Connect or set up database");
            database.addActionListener(event -> LocalSetup.showConnection(this, status));
            card.add(database, layout);
        }

        submit.addActionListener(event -> {
            if (username.getText().isBlank()) {
                status.setText("Enter your username.");
                username.requestFocusInWindow();
                return;
            }
            if (password.getDocument().getLength() == 0) {
                status.setText("Enter your passphrase.");
                password.requestFocusInWindow();
                return;
            }
            show.setSelected(false);
            password.setEchoChar(echo);
            SignIn.submit(this, submit, status, username, password, requiredRole, role -> {
                if (role == Accounts.Role.ADMIN) new Admin();
                else new Dashboard();
            });
        });
        cancel.addActionListener(event -> {
            if (requiredRole != null && Session.hasRole(Accounts.Role.RECEPTION)) new Dashboard();
            dispose();
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent event) {
                cancel.doClick();
            }
        });
        getRootPane().setDefaultButton(submit);
        getRootPane().registerKeyboardAction(event -> cancel.doClick(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        GridBagConstraints center = new GridBagConstraints();
        center.insets = new Insets(18, 18, 18, 18);
        page.add(card, center);
        setContentPane(Ui.scroll(page));
        setMinimumSize(new Dimension(410, 390));
        setSize(590, 580);
        setLocationRelativeTo(null);
        setVisible(true);
        username.requestFocusInWindow();
    }

    private static void addField(JPanel card, GridBagConstraints layout, String caption, JTextField input, char mnemonic) {
        JLabel label = new JLabel(caption);
        label.setLabelFor(input);
        label.setDisplayedMnemonic(mnemonic);
        card.add(label, layout);
        card.add(input, layout);
    }
}
