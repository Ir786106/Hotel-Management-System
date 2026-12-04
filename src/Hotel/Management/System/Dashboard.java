package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class Dashboard extends JFrame {
    private static final Color CANVAS = new Color(0xF5F7FA);
    private static final Color INK = new Color(0x0F172A);
    private static final Color SECONDARY = new Color(0x475569);
    private final JLabel status = new JLabel(" ");
    private final JButton refresh = new JButton("Refresh");
    private final JLabel[] values = new JLabel[5];

    public Dashboard() {
        super("Hotel Management System");
        Branding.apply(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(CANVAS);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("Front desk overview", Branding.mark(), SwingConstants.LEADING);
        title.setForeground(INK);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        page.add(title, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(0, 2, 12, 12));
        metrics.setOpaque(false);
        String[] labels = {"Total rooms", "Ready to assign", "Occupied rooms", "Vacant rooms to clean", "Physical occupancy"};
        for (int index = 0; index < labels.length; index++) {
            JPanel card = new JPanel(new BorderLayout(0, 6));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            JLabel label = new JLabel(labels[index]);
            label.setForeground(SECONDARY);
            JLabel value = new JLabel("—");
            value.setForeground(INK);
            value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
            label.setLabelFor(value);
            values[index] = value;
            card.add(label, BorderLayout.NORTH);
            card.add(value, BorderLayout.CENTER);
            metrics.add(card);
        }
        JScrollPane scroll = new JScrollPane(metrics);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        page.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        status.setForeground(SECONDARY);
        footer.add(status, BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(1, 0, 8, 0));
        actions.setOpaque(false);
        JButton reception = new JButton("Reception");
        JButton admin = new JButton("Administration");
        JButton about = new JButton("About");
        about.addActionListener(event -> Branding.showAbout(this));
        JButton signOut = new JButton("Sign out");
        reception.addActionListener(event -> navigate(Reception::new));
        admin.addActionListener(event -> navigate(Login2::new));
        signOut.addActionListener(event -> {
            Session.signOut();
            for (java.awt.Window window : java.awt.Window.getWindows()) window.dispose();
            new Login();
        });
        refresh.addActionListener(event -> load());
        actions.add(reception);
        actions.add(admin);
        actions.add(refresh);
        actions.add(about);
        actions.add(signOut);
        footer.add(actions, BorderLayout.CENTER);
        page.add(footer, BorderLayout.SOUTH);
        add(page);
        setMinimumSize(new Dimension(580, 410));
        setSize(760, 520);
        setLocationRelativeTo(null);
        setVisible(true);
        load();
    }

    private void navigate(Runnable open) {
        if (!Session.hasRole(Accounts.Role.RECEPTION)) {
            status.setText("Sign out and sign in as reception to continue.");
            return;
        }
        open.run();
        dispose();
    }

    private void load() {
        refresh.setEnabled(false);
        for (JLabel value : values) value.setText("—");
        status.setText("Loading room overview…");
        new SwingWorker<DashboardMetrics, Void>() {
            @Override protected DashboardMetrics doInBackground() throws Exception {
                return DashboardMetrics.load();
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    var metrics = get();
                    values[0].setText(Integer.toString(metrics.total()));
                    values[1].setText(Integer.toString(metrics.available()));
                    values[2].setText(Integer.toString(metrics.occupied()));
                    values[3].setText(Integer.toString(metrics.dirtyVacant()));
                    var occupancy = metrics.occupancyPercent();
                    values[4].setText(occupancy.isPresent() ? occupancy.getAsInt() + "%" : "—");
                    status.setText(metrics.total() == 0 ? "No rooms are configured." : "Current room status");
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Refresh interrupted.");
                } catch (ExecutionException failure) {
                    status.setText("Room overview unavailable. Check the connection and try Refresh.");
                } finally {
                    refresh.setEnabled(true);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}
