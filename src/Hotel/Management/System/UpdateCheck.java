package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;

public class UpdateCheck extends JFrame {

    RoundedTextField textFieldRoom, textFieldName, textFieldCheckIn, textFieldDeposit, textFieldPending;
    Choice choiceID;
    String oldRoomNumber = "";

    public UpdateCheck() {
        // UI Panel Setup
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(180, 200, 100, 255));
        panel.setBounds(5, 5, 940, 490);
        add(panel);

        JLabel label = new JLabel("Check in Detail");
        label.setBounds(124, 11, 222, 30);
        label.setFont(new Font("Tahoma", Font.BOLD, 20));
        panel.add(label);

        panel.add(new JLabel(new ImageIcon(new ImageIcon(ClassLoader.getSystemResource("icon/updated.png")).getImage().getScaledInstance(300, 300, Image.SCALE_DEFAULT))) {{
            setBounds(500, 60, 300, 300);
        }});

        // Customer ID Dropdown
        panel.add(new JLabel("ID:") {{
            setBounds(25, 88, 46, 14);
        }});
        choiceID = new Choice();
        choiceID.setBounds(248, 84, 140, 20);
        panel.add(choiceID);

        loadCustomerIDs(); // Load dropdown values

        // Room number
        panel.add(new JLabel("Room number:") {{
            setBounds(25, 129, 107, 14);
        }});
        textFieldRoom = new RoundedTextField(20);
        textFieldRoom.setBounds(248, 129, 140, 25);
        textFieldRoom.setBackground(new Color(207, 201, 148));
        panel.add(textFieldRoom);

        // Name
        panel.add(new JLabel("Name:") {{
            setBounds(25, 174, 97, 14);
        }});
        textFieldName = new RoundedTextField(10);
        textFieldName.setBounds(248, 174, 140, 25);
        textFieldName.setBackground(new Color(207, 201, 148));
        panel.add(textFieldName);

        // Check-in time
        panel.add(new JLabel("Checked In:") {{
            setBounds(25, 216, 97, 14);
        }});
        textFieldCheckIn = new RoundedTextField(10);
        textFieldCheckIn.setBounds(248, 216, 140, 20);
        textFieldCheckIn.setBackground(new Color(207, 201, 148));
        textFieldCheckIn.setEditable(false);
        panel.add(textFieldCheckIn);

        // Deposit
        panel.add(new JLabel("Amount Paid:") {{
            setBounds(25, 261, 97, 14);
        }});
        textFieldDeposit = new RoundedTextField(10);
        textFieldDeposit.setEditable(false);
        textFieldDeposit.setBounds(248, 261, 140, 20);
        textFieldDeposit.setBackground(new Color(207, 201, 148));
        panel.add(textFieldDeposit);

        // Pending
        panel.add(new JLabel("Pending Amount:") {{
            setBounds(25, 302, 130, 14);
        }});
        textFieldPending = new RoundedTextField(10);
        textFieldPending.setBounds(248, 302, 140, 20);
        textFieldPending.setBackground(new Color(207, 201, 148));
        textFieldPending.setEditable(false);
        panel.add(textFieldPending);

        // Buttons
        JButton checkButton = new RoundedButton("Check");
        checkButton.setBounds(380, 378, 89, 23);
        checkButton.setBackground(new Color(184, 134, 11));
        panel.add(checkButton);

        JButton updateButton = new RoundedButton("Update");
        updateButton.setBounds(168, 378, 89, 23);
        updateButton.setBackground(new Color(184, 134, 11));
        panel.add(updateButton);

        JButton backButton = new RoundedButton("Back");
        backButton.setBounds(281, 378, 89, 23);
        backButton.setBackground(new Color(184, 134, 11));
        panel.add(backButton);
        backButton.addActionListener(e -> dispose());

        // Events
        checkButton.addActionListener(e -> loadCustomerDetails());
        choiceID.addItemListener(e -> loadCustomerDetails());
        updateButton.addActionListener(e -> updateCustomerDetails());


        // Frame setup
        setLayout(null);
        setLocation(300, 100);
        setSize(950, 500);
        setVisible(true);
    }

    private String loadedCustomerId;

    private void loadCustomerIDs() {
        choiceID.removeAll();
        try {
            for (String id : StayOperations.activeCustomers()) choiceID.add(id);
        } catch (java.sql.SQLException failure) {
            textFieldPending.setText("Unavailable");
        }
    }

    private void loadCustomerDetails() {
        loadedCustomerId = null;
        oldRoomNumber = null;
        String id = choiceID.getSelectedItem();
        if (id == null) return;
        String sql = "SELECT checkintotime FROM customer WHERE number = ?";
        try (var db = Database.open(); var query = db.prepareStatement(sql)) {
            var balance = StayOperations.balance(id);
            query.setString(1, id);
            try (var row = query.executeQuery()) {
                if (!row.next()) return;
                textFieldCheckIn.setText(row.getString(1));
            }
            oldRoomNumber = balance.room();
            textFieldRoom.setText(balance.room());
            textFieldName.setText(balance.name());
            textFieldDeposit.setText(balance.deposit().toPlainString());
            textFieldPending.setText(balance.pending().toPlainString());
            loadedCustomerId = id;
        } catch (java.sql.SQLException failure) {
            textFieldPending.setText("Unavailable");
        }
    }

    // Update data in DB
    private void updateCustomerDetails() {
        try {
            String id = choiceID.getSelectedItem();
            String room = textFieldRoom.getText();
            String name = textFieldName.getText();
            String deposit = textFieldDeposit.getText();
            if (id == null || !id.equals(loadedCustomerId) || oldRoomNumber == null || room.isBlank() || name.isBlank()) {
                JOptionPane.showMessageDialog(this, "Load an active stay and enter a room and guest name.");
                return;
            }
            StayOperations.update(id, oldRoomNumber, room.strip(), name.strip(), StayOperations.amount(deposit));
            JOptionPane.showMessageDialog(this, "Stay updated.");
            loadCustomerDetails();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Stay could not be updated. Check the amount and reload the stay.");
        }
    }

    public static void main(String[] args) {
        new UpdateCheck();
    }
}
