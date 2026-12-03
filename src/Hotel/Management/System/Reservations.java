package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

final class Reservations extends JFrame {
    private final JTable table = new JTable();
    private final JLabel status = new JLabel(" ");
    private final JButton refresh = new JButton("Refresh");
    private final JButton create = new JButton("New reservation");
    private final JButton checkIn = new JButton("Check in");
    private final JButton cancel = new JButton("Cancel reservation");
    private List<RoomReservations.Booking> bookings = List.of();
    private boolean busy;

    Reservations() {
        super("Hotel Management System — Reservations");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        for (JButton action : List.of(refresh, create, checkIn, cancel)) actions.add(action);
        refresh.addActionListener(event -> load());
        create.addActionListener(event -> create());
        checkIn.addActionListener(event -> checkIn());
        cancel.addActionListener(event -> cancel());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> updateActions());
        table.getAccessibleContext().setAccessibleName("Reservations");
        add(actions, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(600, 350));
        setSize(850, 460);
        setLocationRelativeTo(null);
        setVisible(true);
        load();
    }

    private void load() {
        run(RoomReservations::list, rows -> {
            bookings = rows;
            var model = new DefaultTableModel(new String[]{"Reference", "Room", "Guest", "Arrival", "Departure", "Status"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (var row : rows) model.addRow(new Object[]{row.reference(), row.room(), row.guest(), row.arrival(), row.departure(), row.status()});
            table.setModel(model);
            status.setText(rows.isEmpty() ? "No reservations found." : "Showing up to 500 reservations.");
        });
    }

    private void create() {
        var today = LocalDate.now();
        var room = new JTextField(20);
        var guest = new JTextField(20);
        var arrival = new JTextField(today.toString(), 20);
        var departure = new JTextField(today.plusDays(1).toString(), 20);
        JPanel form = form("Room number", room, "Guest name", guest, "Arrival (YYYY-MM-DD)", arrival,
                "Departure (YYYY-MM-DD)", departure);
        if (JOptionPane.showConfirmDialog(this, form, "New reservation", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        try {
            LocalDate from = LocalDate.parse(arrival.getText().strip());
            LocalDate until = LocalDate.parse(departure.getText().strip());
            if (!until.isAfter(from) || from.isBefore(today) || room.getText().isBlank() || guest.getText().isBlank()
                    || room.getText().strip().length() > 20 || guest.getText().strip().length() > 30) {
                status.setText("Enter a valid room, guest and date range.");
                return;
            }
            String roomNumber = room.getText();
            String guestName = guest.getText();
            run(() -> RoomReservations.reserve(roomNumber, guestName, from, until), reference -> {
                JOptionPane.showMessageDialog(this, "Reservation confirmed: " + reference);
                SwingUtilities.invokeLater(this::load);
            });
        } catch (java.time.format.DateTimeParseException invalid) {
            status.setText("Use valid ISO dates (YYYY-MM-DD).");
        }
    }

    private void checkIn() {
        var booking = selection();
        if (booking == null) return;
        var document = new JTextField(20);
        var documentNumber = new JTextField(20);
        var gender = new JTextField(20);
        var country = new JTextField(20);
        var deposit = new JTextField("0.00", 20);
        JPanel form = form("Document type", document, "Document reference", documentNumber, "Gender", gender, "Issuing country", country, "Deposit", deposit);
        if (JOptionPane.showConfirmDialog(this, form, "Check in to room " + booking.room(), JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        try {
            var amount = StayOperations.amount(deposit.getText());
            String kind = document.getText();
            String identity = documentNumber.getText();
            String presentation = gender.getText();
            String nationality = country.getText();
            if (kind.isBlank() || identity.isBlank() || presentation.isBlank() || nationality.isBlank()) {
                status.setText("Fill in the required guest fields.");
                return;
            }
            run(() -> {
                RoomReservations.checkIn(booking.reference(), kind, identity, presentation, nationality, amount);
                return null;
            }, result -> SwingUtilities.invokeLater(this::load));
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            status.setText("Enter a nonnegative deposit with up to two decimal places.");
        }
    }

    private void cancel() {
        var booking = selection();
        if (booking == null || JOptionPane.showConfirmDialog(this, "Cancel the reservation for room " + booking.room() + "?",
                "Cancel reservation", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        run(() -> {
            RoomReservations.cancel(booking.reference());
            return null;
        }, result -> SwingUtilities.invokeLater(this::load));
    }

    private RoomReservations.Booking selection() {
        int row = table.getSelectedRow();
        return row >= 0 && row < bookings.size() ? bookings.get(row) : null;
    }

    private void updateActions() {
        var booking = selection();
        boolean confirmed = !busy && booking != null && "CONFIRMED".equals(booking.status());
        create.setEnabled(!busy);
        refresh.setEnabled(!busy);
        checkIn.setEnabled(confirmed && !LocalDate.now().isBefore(booking.arrival()) && LocalDate.now().isBefore(booking.departure()));
        cancel.setEnabled(confirmed);
    }

    private <T> void run(Callable<T> action, Consumer<T> onSuccess) {
        if (busy) return;
        busy = true;
        updateActions();
        status.setText("Working…");
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return action.call(); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                    status.setText("Action interrupted. Refresh and retry.");
                } catch (ExecutionException failure) {
                    status.setText("Action could not be completed. Check room eligibility, date conflicts and the connection.");
                } finally {
                    busy = false;
                    updateActions();
                }
            }
        }.execute();
    }

    private static JPanel form(Object... fields) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int index = 0; index < fields.length; index += 2) {
            JLabel caption = new JLabel((String) fields[index]);
            JComponent field = (JComponent) fields[index + 1];
            caption.setLabelFor(field);
            panel.add(caption);
            panel.add(field);
        }
        return panel;
    }
}
