package Hotel.Management.System;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.awt.*;
import java.sql.*;

public class TotalIncome extends JFrame {

    private JTable customerTable;
    private RoundedTextField totalIncomeField;
    private RoundedTextField totalCustomersField;

    public TotalIncome() {
        setTitle("Total Income");
        setLayout(null);
        setSize(1000, 500);
        setLocation(280, 150); // Set specific location on screen
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(180, 200, 100, 255)); // Frame background color

        JLabel labelIncome = new JLabel("Total Deposits:");
        labelIncome.setBounds(30, 30, 150, 30);
        labelIncome.setFont(new Font("Tahoma", Font.BOLD, 15));
        labelIncome.setForeground(Color.BLACK);
        add(labelIncome);

        totalIncomeField = new RoundedTextField(10);
        totalIncomeField.setBounds(150, 30, 200, 30);
        totalIncomeField.setEditable(false);
        totalIncomeField.setBackground(new Color(207, 201, 148)); // TextField background color
        add(totalIncomeField);

        JLabel labelCustomers = new JLabel("Total Customers:");
        labelCustomers.setBounds(380, 30, 150, 30);
        labelCustomers.setFont(new Font("Tahoma", Font.BOLD, 15));
        labelCustomers.setForeground(Color.BLACK);
        add(labelCustomers);

        totalCustomersField = new RoundedTextField(10);
        totalCustomersField.setBounds(510, 30, 200, 30);
        totalCustomersField.setEditable(false);
        totalCustomersField.setBackground(new Color(207, 201, 148)); // TextField background color
        add(totalCustomersField);

        RoundedButton calculateButton = new RoundedButton("Calculate");
        calculateButton.setBounds(750, 30, 100, 30);
        calculateButton.setBackground(new Color(218, 236, 141)); // Button color
        add(calculateButton);

        customerTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(customerTable);
        scrollPane.setBounds(30, 100, 920, 330);
        add(scrollPane);

        calculateButton.addActionListener(e -> calculateTotalIncome());

        setVisible(true);
    }

    private void calculateTotalIncome() {
        if (!Session.hasRole(Accounts.Role.RECEPTION)) {
            JOptionPane.showMessageDialog(this, "Sign in as reception to view the deposit summary.");
            return;
        }
        try (var conn = Database.open(); var stmt = conn.createStatement()) {

            String query = "SELECT c.name, c.document, c.room, c.deposit, r.price, " +
                    "c.checkintotime, c.checkout_time " +
                    "FROM customer c JOIN room r ON c.room = r.roomnumber " +
                    "WHERE c.checkintotime IS NOT NULL AND c.checkintotime != ''";

            ResultSet rs = stmt.executeQuery(query);

            String[] columnNames = {
                    "Customer Name", "Customer ID", "Room Number", "Deposit",
                    "Room Price", "Pending Amount", "Check-In Time", "Check-Out Time"
            };

            DefaultTableModel model = new DefaultTableModel(columnNames, 0);

            BigDecimal totalIncome = BigDecimal.ZERO;
            int totalCustomers = 0;

            while (rs.next()) {
                String name = rs.getString("name");
                String document = rs.getString("document");
                String room = rs.getString("room");
                BigDecimal deposit = rs.getBigDecimal("deposit");
                BigDecimal price = rs.getBigDecimal("price");
                String checkin = rs.getString("checkintotime");
                String checkout = rs.getString("checkout_time");
                if (price == null || deposit == null) throw new java.sql.SQLException("Incomplete balance data.");
                BigDecimal pending = price.subtract(deposit);

                model.addRow(new Object[]{
                        name, document, room, deposit, price, pending, checkin, checkout
                });

                totalIncome = totalIncome.add(deposit);
                totalCustomers++;
            }

            if (totalCustomers == 0) {
                JOptionPane.showMessageDialog(this, "No customer records found.");
            }

            totalIncomeField.setText(String.valueOf(totalIncome));
            totalCustomersField.setText(String.valueOf(totalCustomers));
            customerTable.setModel(model);

            // Set table background and foreground colors
            customerTable.setBackground(new Color(207, 201, 148));
            customerTable.setForeground(Color.BLACK);
            customerTable.setRowHeight(25);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, "Deposit summary is unavailable.");
        }
    }

    public static void main(String[] args) {
        new TotalIncome();
    }
}
