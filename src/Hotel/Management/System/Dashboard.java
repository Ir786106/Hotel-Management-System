package Hotel.Management.System;

import java.awt.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Dashboard extends Workspace {
    private final JLabel status = Ui.muted(" ");
    private final JButton refresh = new JButton("Refresh");
    private final JLabel[] values = new JLabel[5];
    private final JProgressBar occupancy = new JProgressBar(0, 100);

    public Dashboard() {
        super("Front desk", Accounts.Role.RECEPTION);
        var reservations = new Destination("Reservations", "B", Reservations::new);
        var checkIn = new Destination("Walk-in check-in", "+", NewCustomer::new);
        var rooms = new Destination("Rooms and housekeeping", "R", Room::new);
        var checkout = new Destination("Check-out", "−", CheckOut::new);
        group("HOTEL OPERATIONS", reservations, checkIn, checkout, rooms,
                new Destination("Search rooms", "S", SearchRoom::new),
                new Destination("Guests and stays", "G", CustomerInfo::new),
                new Destination("Update stay", "U", UpdateCheck::new));
        group("HOTEL TEAM", new Destination("Employees", "E", Employee::new),
                new Destination("Managers", "M", ManagerInfo::new),
                new Destination("Departments", "D", Department::new),
                new Destination("Transport", "T", PickUp::new));
        group("FINANCE", new Destination("Pending amount", "$", PendingAmount::new),
                new Destination("Folio reconciliation", "F", TotalIncome::new));

        var page = new JPanel(new BorderLayout(0, 18));
        page.setBorder(new EmptyBorder(24, 24, 24, 24));
        var header = new JPanel(new BorderLayout(12, 4));
        header.setOpaque(false);
        header.add(Ui.heading("Front desk overview"), BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);
        header.add(status, BorderLayout.SOUTH);
        page.add(header, BorderLayout.NORTH);
        var metrics = new JPanel(new GridLayout(0, 2, 12, 12));
        metrics.setOpaque(false);
        String[] labels = {"Total rooms", "Ready to assign", "Occupied rooms", "Vacant rooms to clean", "Physical occupancy"};
        for (int index = 0; index < labels.length; index++) {
            var card = Ui.surface(new BorderLayout(0, 6));
            var label = Ui.muted(labels[index]);
            var value = Ui.heading("—");
            label.setLabelFor(value);
            values[index] = value;
            card.add(label, BorderLayout.NORTH);
            card.add(value, BorderLayout.CENTER);
            if (index == labels.length - 1) {
                occupancy.setVisible(false);
                occupancy.getAccessibleContext().setAccessibleName("Physical room occupancy percentage");
                card.add(occupancy, BorderLayout.SOUTH);
            }
            metrics.add(card);
        }
        var quickActions = Ui.surface(new BorderLayout(0, 8));
        quickActions.add(new JLabel("Quick actions"), BorderLayout.NORTH);
        var links = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        links.setOpaque(false);
        for (var destination : new Destination[]{reservations, checkIn, checkout, rooms}) {
            var button = new JButton(destination.label());
            button.setEnabled(Session.hasRole(Accounts.Role.RECEPTION));
            button.addActionListener(event -> open(destination));
            links.add(button);
        }
        quickActions.add(links, BorderLayout.CENTER);
        var body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(metrics, BorderLayout.NORTH);
        body.add(quickActions, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        refresh.addActionListener(event -> load());
        getRootPane().registerKeyboardAction(event -> refresh.doClick(),
                KeyStroke.getKeyStroke("control R"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        showWorkspace(page);
        load();
    }

    private void load() {
        refresh.setEnabled(false);
        for (JLabel value : values) value.setText("—");
        occupancy.setVisible(false);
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
                    var percent = metrics.occupancyPercent();
                    if (percent.isPresent()) {
                        occupancy.setValue(percent.getAsInt());
                        occupancy.setVisible(true);
                        values[4].setText(percent.getAsInt() + "%");
                    }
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

    public static void main(String[] args) { Splash.main(args); }
}
