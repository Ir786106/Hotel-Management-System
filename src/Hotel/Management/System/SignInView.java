package Hotel.Management.System;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

class SignInView extends JFrame {
    SignInView(String heading, Accounts.Role requiredRole) {
        super("Hotel Management System — " + heading);
        Branding.apply(this);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(new Color(0xF5F7FA));
        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        card.setBackground(Color.WHITE);
        GridBagConstraints layout = new GridBagConstraints();
        layout.gridx = 0;
        layout.weightx = 1;
        layout.fill = GridBagConstraints.HORIZONTAL;
        layout.insets = new Insets(4, 0, 4, 0);
        JLabel brand = new JLabel("Hotel Management System", Branding.mark(), SwingConstants.LEADING);
        brand.setForeground(new Color(0x1D4ED8));
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 15f));
        card.add(brand, layout);
        JLabel title = new JLabel(heading);
        title.setForeground(new Color(0x0F172A));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 23f));
        card.add(title, layout);

        JTextField username = new JTextField(24);
        JPasswordField password = new JPasswordField(24);
        addField(card, layout, "Username", username, 'U');
        addField(card, layout, "Passphrase", password, 'P');

        JButton submit = new JButton("Sign in");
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

        submit.addActionListener(event -> {
            if (username.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Enter your username.");
                username.requestFocusInWindow();
                return;
            }
            SignIn.submit(this, submit, username, password, requiredRole, role -> {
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
        setContentPane(page);
        setMinimumSize(new Dimension(380, 350));
        setSize(560, 420);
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
