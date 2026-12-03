package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;

public class PendingAmount extends JFrame {

    private JComboBox<String> customerComboBox;
    private RoundedTextField pendingAmountField;
    private RoundedTextField customerNameField;

    public PendingAmount() {
        setTitle("Pending Amount");
        setLayout(null);
        setSize(400, 300);
        setLocation(500, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(180, 200, 100)); // Set background color

        JLabel label = new JLabel("Customer ID:");
        label.setBounds(30, 30, 150, 30);
        label.setFont(new Font("Tahoma", Font.BOLD, 15));
        label.setForeground(Color.BLACK);
        add(label);

        customerComboBox = new JComboBox<>();
        customerComboBox.setBounds(180, 30, 150, 30);
        add(customerComboBox);

        // Load customer IDs into the combo box
        loadCustomerIDs();

        RoundedButton calculateButton = new RoundedButton("Calculate Pending Amount");
        calculateButton.setBounds(30, 80, 300, 30);
        calculateButton.setBackground(new Color(218, 236, 141)); // Set button color
        add(calculateButton);

        // Field to display the customer's name
        customerNameField = new RoundedTextField(10);
        customerNameField.setBounds(30, 130, 300, 30);
        customerNameField.setEditable(false);
        customerNameField.setBackground(new Color(207, 201, 148)); // Set text field color
        add(customerNameField);

        // Field to display the pending amount
        pendingAmountField = new RoundedTextField(10);
        pendingAmountField.setBounds(30, 170, 300, 30);
        pendingAmountField.setEditable(false);
        pendingAmountField.setBackground(new Color(207, 201, 148)); // Set text field color
        add(pendingAmountField);

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculatePendingAmount();
            }
        });

        setVisible(true);
    }

    private void loadCustomerIDs() {
        try {
            for (String id : StayOperations.activeCustomers()) customerComboBox.addItem(id);
        } catch (java.sql.SQLException failure) {
            JOptionPane.showMessageDialog(this, "Unable to load active stays.");
        }
    }

    private void calculatePendingAmount() {
        String id = (String) customerComboBox.getSelectedItem();
        customerNameField.setText("");
        pendingAmountField.setText("");
        if (id == null) return;
        try {
            var balance = StayOperations.balance(id);
            customerNameField.setText("Customer Name: " + balance.name());
            pendingAmountField.setText("Folio balance: " + balance.pending().toPlainString() + " " + balance.folio().currency());
        } catch (java.sql.SQLException failure) {
            JOptionPane.showMessageDialog(this, "Unable to load the selected stay balance.");
        }
    }

    public static void main(String[] args) {
        new PendingAmount();
    }
}
