package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AddRoom extends JFrame implements ActionListener {

    RoundedTextField t2, t4;
    JComboBox<String> t3, t5, t6;
    RoundedButton b1, b2;

    AddRoom() {
        var fields = new Ui.Fields();
        fields.addRow("Room number", t2 = new RoundedTextField(22));
        fields.addRow("Availability", t3 = new JComboBox<>(new String[]{"Available", "Occupied"}));
        fields.addRow("Nightly rate", t4 = new RoundedTextField(22));
        fields.addRow("Cleaning status", t5 = new JComboBox<>(new String[]{"Clean", "Dirty"}));
        fields.addRow("Bed type", t6 = new JComboBox<>(new String[]{"Single Bed", "Double Bed"}));
        b1 = new RoundedButton("Add room");
        b2 = new RoundedButton("Close");
        b1.addActionListener(this);
        b2.addActionListener(this);
        fields.actions(b1, b2);
        Ui.form(this, "Add room", "Set the initial availability, condition, and rate.", fields, 630, 490, true);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == b2) {
            dispose();
            return;
        }
        String room = t2.getText();
        String availability = (String) t3.getSelectedItem();
        String condition = (String) t5.getSelectedItem();
        String type = (String) t6.getSelectedItem();
        int price;
        try {
            price = Integer.parseInt(t4.getText());
        } catch (NumberFormatException invalid) {
            JOptionPane.showMessageDialog(this, "Enter a valid whole number for the rate.");
            return;
        }
        b1.setEnabled(false);
        Ui.work(this, () -> {
            Session.require(Accounts.Role.ADMIN);
            try (var db = Database.open();
                 var insert = db.prepareStatement("INSERT INTO room VALUES (?, ?, ?, ?, ?)")) {
                insert.setString(1, room);
                insert.setString(2, availability);
                insert.setString(3, condition);
                insert.setInt(4, price);
                insert.setString(5, type);
                insert.executeUpdate();
                return true;
            } catch (SQLIntegrityConstraintViolationException duplicate) {
                return false;
            }
        }, saved -> {
            if (saved) {
                JOptionPane.showMessageDialog(this, "Room added.");
                dispose();
            } else JOptionPane.showMessageDialog(this, "Room number already exists.");
        }, () -> JOptionPane.showMessageDialog(this, "Room could not be saved. Check the connection and permissions."),
                () -> b1.setEnabled(true));
    }

    public static void main(String[] args) {
        new AddRoom();
    }
}
