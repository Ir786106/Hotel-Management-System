package Hotel.Management.System;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

final class Reservations extends JFrame {
    private final JTable table = Ui.table();
    private final JLabel status = Ui.muted(" ");
    private final JButton refresh = new JButton("Refresh");
    private final JButton create = new JButton("New reservation");
    private final JButton checkIn = new JButton("Check in");
    private final JButton cancel = new JButton("Cancel reservation");
    private final JComboBox<String> state = new JComboBox<>(new String[]{"All statuses", "CONFIRMED", "CHECKED_IN", "CANCELED"});
    private final JComboBox<String> dates = new JComboBox<>(new String[]{"All dates", "Arriving today", "Departing today", "Upcoming"});
    private final JTextField search = new JTextField(14);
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
        state.getAccessibleContext().setAccessibleName("Filter by reservation status");
        state.addActionListener(event -> filter());
        dates.getAccessibleContext().setAccessibleName("Filter by reservation date");
        dates.addActionListener(event -> filter());
        var filters = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        var queryLabel = new JLabel("Guest, room, or reference");
        queryLabel.setLabelFor(search);
        filters.add(queryLabel);
        filters.add(search);
        filters.add(state);
        filters.add(dates);
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent event) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent event) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent event) { filter(); }
        });
        Ui.primary(create);
        var tools = new JPanel(new BorderLayout());
        tools.add(actions, BorderLayout.NORTH);
        tools.add(filters, BorderLayout.SOUTH);
        var body = new JPanel(new BorderLayout(0, 8));
        body.add(tools, BorderLayout.NORTH);
        body.add(Ui.scroll(table), BorderLayout.CENTER);
        body.add(status, BorderLayout.SOUTH);
        Ui.form(this, "Reservations", "Review dated bookings, check in guests, or cancel a confirmed reservation.", body, 980, 560, false);
        getRootPane().registerKeyboardAction(event -> search.requestFocusInWindow(),
                KeyStroke.getKeyStroke("control F"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        load();
    }

    private void load() {
        load("");
    }

    private void load(String notice) {
        run(RoomReservations::list, rows -> {
            bookings = rows;
            var model = new DefaultTableModel(new String[]{"Reference", "Room", "Guest", "Arrival", "Departure", "Status"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (var row : rows) model.addRow(new Object[]{row.reference(), row.room(), row.guest(), row.arrival(), row.departure(), row.status()});
            table.setModel(model);
            filter();
            status.setText(notice.isEmpty()
                    ? (rows.isEmpty() ? "No reservations found." : "Showing up to 500 reservations.")
                    : notice);
        });
    }

    private void create() {
        var today = LocalDate.now();
        var room = new JTextField(20);
        var guest = new JTextField(20);
        var arrival = dateControl(today);
        var departure = dateControl(today.plusDays(1));
        JPanel form = form("Room number", room, "Guest name", guest, "Arrival (YYYY-MM-DD)", arrival,
                "Departure (YYYY-MM-DD)", departure);
        if (JOptionPane.showConfirmDialog(this, form, "New reservation", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        try {
            LocalDate from = dateValue(arrival);
            LocalDate until = dateValue(departure);
            if (!until.isAfter(from) || from.isBefore(today) || room.getText().isBlank() || guest.getText().isBlank()
                    || room.getText().strip().length() > 20 || guest.getText().strip().length() > 30) {
                status.setText("Enter a valid room, guest and date range.");
                return;
            }
            String roomNumber = room.getText();
            String guestName = guest.getText();
            run(() -> RoomReservations.reserve(roomNumber, guestName, from, until),
                    reference -> SwingUtilities.invokeLater(() -> load("Reservation confirmed: " + reference)));
        } catch (java.text.ParseException invalid) {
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
            }, result -> SwingUtilities.invokeLater(() -> load("Guest checked in.")));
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
        }, result -> SwingUtilities.invokeLater(() -> load("Reservation canceled.")));
    }

    private RoomReservations.Booking selection() {
        int selected = table.getSelectedRow();
        int row = selected < 0 ? -1 : table.convertRowIndexToModel(selected);
        return row >= 0 && row < bookings.size() ? bookings.get(row) : null;
    }

    private void filter() {
        if (table.getColumnCount() < 6) return;
        @SuppressWarnings("unchecked")
        var sorter = (javax.swing.table.TableRowSorter<DefaultTableModel>) table.getRowSorter();
        var term = RowFilter.<DefaultTableModel, Integer>regexFilter(
                "(?i)" + java.util.regex.Pattern.quote(search.getText().strip()), 0, 1, 2);
        LocalDate today = LocalDate.now();
        sorter.setRowFilter(new RowFilter<>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> row) {
                var booking = bookings.get(row.getIdentifier());
                boolean matchesDate = switch (dates.getSelectedIndex()) {
                    case 1 -> booking.arrival().equals(today);
                    case 2 -> booking.departure().equals(today);
                    case 3 -> booking.arrival().isAfter(today);
                    default -> true;
                };
                return term.include(row) && matchesDate
                        && (state.getSelectedIndex() == 0 || booking.status().equals(state.getSelectedItem()));
            }
        });
    }

    private static JSpinner dateControl(LocalDate date) {
        var zone = java.time.ZoneId.systemDefault();
        var value = java.util.Date.from(date.atStartOfDay(zone).toInstant());
        var dateField = new JSpinner(new SpinnerDateModel(value, null, null, java.util.Calendar.DAY_OF_MONTH));
        var editor = new JSpinner.DateEditor(dateField, "yyyy-MM-dd");
        editor.getFormat().setLenient(false);
        dateField.setEditor(editor);
        return dateField;
    }

    private static LocalDate dateValue(JSpinner date) throws java.text.ParseException {
        date.commitEdit();
        return ((java.util.Date) date.getValue()).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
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
