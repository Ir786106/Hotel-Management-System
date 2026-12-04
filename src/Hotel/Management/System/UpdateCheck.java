package Hotel.Management.System;

import javax.swing.*;
import java.awt.event.*;
import java.sql.ResultSet;

public class UpdateCheck extends JFrame {

    RoundedTextField textFieldRoom, textFieldName, textFieldCheckIn, textFieldDeposit, textFieldPending;
    JComboBox<String> choiceID;
    String oldRoomNumber = "";

    public UpdateCheck() {
        var fields = new Ui.Fields();
        fields.addRow("Active stay", choiceID = new JComboBox<>());
        fields.addRow("Room number", textFieldRoom = new RoundedTextField(20));
        fields.addRow("Guest name", textFieldName = new RoundedTextField(22));
        fields.addRow("Checked in", textFieldCheckIn = new RoundedTextField(22));
        fields.addRow("Deposit recorded", textFieldDeposit = new RoundedTextField(22));
        fields.addRow("Pending amount", textFieldPending = new RoundedTextField(22));
        for (var input : new JTextField[]{textFieldCheckIn, textFieldDeposit, textFieldPending}) input.setEditable(false);
        var load = new JButton("Load stay");
        var save = new JButton("Save changes");
        var reload = new JButton("Reload stays");
        load.addActionListener(event -> loadCustomerDetails());
        save.addActionListener(event -> updateCustomerDetails());
        reload.addActionListener(event -> loadCustomerIDs());
        fields.actions(load, save, reload);
        Ui.form(this, "Update stay", "Load an active stay before changing its room or guest name.", fields, 720, 555, true);
        loadCustomerIDs();
    }

    private String loadedCustomerId;
    private boolean busy;

    private void loadCustomerIDs() {
        if (busy) return;
        busy = true;
        loadedCustomerId = null;
        choiceID.removeAllItems();
        textFieldPending.setText("Loading stays…");
        Ui.work(this, StayOperations::activeCustomers, ids -> {
            for (String id : ids) choiceID.addItem(id);
            textFieldPending.setText(ids.isEmpty() ? "No active stays." : "Load the selected stay.");
        }, () -> textFieldPending.setText("Stays unavailable. Reload to retry."), () -> busy = false);
    }

    private record Details(StayOperations.Balance balance, String checkedIn) {}

    private void loadCustomerDetails() {
        String id = (String) choiceID.getSelectedItem();
        if (busy || id == null) return;
        busy = true;
        loadedCustomerId = null;
        textFieldPending.setText("Loading balance…");
        Ui.work(this, () -> {
            var balance = StayOperations.balance(id);
            try (var db = Database.open(); var query = db.prepareStatement(
                    "SELECT checkintotime FROM customer WHERE number = ?")) {
                query.setString(1, id);
                try (var row = query.executeQuery()) {
                    if (!row.next()) throw new java.sql.SQLException("Stay unavailable.");
                    return new Details(balance, row.getString(1));
                }
            }
        }, details -> {
            if (!id.equals(choiceID.getSelectedItem())) {
                textFieldPending.setText("Load the selected stay.");
                return;
            }
            var balance = details.balance();
            oldRoomNumber = balance.room();
            textFieldRoom.setText(balance.room());
            textFieldName.setText(balance.name());
            textFieldCheckIn.setText(details.checkedIn());
            textFieldDeposit.setText(balance.deposit().toPlainString());
            textFieldPending.setText(balance.pending().toPlainString());
            loadedCustomerId = id;
        }, () -> textFieldPending.setText("Stay unavailable. Reload to retry."), () -> busy = false);
    }

    private void updateCustomerDetails() {
        if (busy) return;
        String id = (String) choiceID.getSelectedItem();
        String room = textFieldRoom.getText().strip();
        String name = textFieldName.getText().strip();
        String oldRoom = oldRoomNumber;
        if (id == null || !id.equals(loadedCustomerId) || oldRoom == null || room.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load an active stay and enter a room and guest name.");
            return;
        }
        String deposit = textFieldDeposit.getText();
        busy = true;
        loadedCustomerId = null;
        Ui.work(this, () -> {
            StayOperations.update(id, oldRoom, room, name, StayOperations.amount(deposit));
            return null;
        }, saved -> {
            JOptionPane.showMessageDialog(this, "Stay updated.");
            SwingUtilities.invokeLater(this::loadCustomerDetails);
        }, () -> textFieldPending.setText("Update failed. Reload the stay and check room eligibility."),
                () -> busy = false);
    }

    public static void main(String[] args) {
        new UpdateCheck();
    }
}
