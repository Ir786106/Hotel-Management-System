package Hotel.Management.System;

import javax.swing.*;
import java.sql.ResultSet;

public class PendingAmount extends JFrame {

    private JComboBox<String> customerComboBox;
    private RoundedTextField pendingAmountField;
    private RoundedTextField customerNameField;

    public PendingAmount() {
        var fields = new Ui.Fields();
        fields.addRow("Active stay", customerComboBox = new JComboBox<>());
        fields.addRow("Guest name", customerNameField = new RoundedTextField(22));
        fields.addRow("Folio balance", pendingAmountField = new RoundedTextField(22));
        customerNameField.setEditable(false);
        pendingAmountField.setEditable(false);
        var calculate = new JButton("Load balance");
        var reload = new JButton("Reload stays");
        calculate.addActionListener(event -> calculatePendingAmount());
        reload.addActionListener(event -> loadCustomerIDs());
        fields.actions(calculate, reload);
        Ui.form(this, "Pending amount", "Review the recorded balance for an active stay.", fields, 620, 420, true);
        loadCustomerIDs();
    }

    private boolean busy;

    private void loadCustomerIDs() {
        if (busy) return;
        busy = true;
        customerComboBox.removeAllItems();
        customerNameField.setText("");
        pendingAmountField.setText("Loading stays…");
        Ui.work(this, StayOperations::activeCustomers, ids -> {
            for (String id : ids) customerComboBox.addItem(id);
            pendingAmountField.setText(ids.isEmpty() ? "No active stays." : "");
        }, () -> pendingAmountField.setText("Stays unavailable. Reload to retry."), () -> busy = false);
    }

    private void calculatePendingAmount() {
        String id = (String) customerComboBox.getSelectedItem();
        if (busy || id == null) return;
        busy = true;
        customerNameField.setText("");
        pendingAmountField.setText("Loading balance…");
        Ui.work(this, () -> StayOperations.balance(id), balance -> {
            if (id.equals(customerComboBox.getSelectedItem())) {
                customerNameField.setText(balance.name());
                pendingAmountField.setText(balance.pending().toPlainString() + " " + balance.folio().currency());
            } else pendingAmountField.setText("Load the selected stay.");
        }, () -> pendingAmountField.setText("Balance unavailable. Check the connection and retry."), () -> busy = false);
    }

    public static void main(String[] args) {
        new PendingAmount();
    }
}
