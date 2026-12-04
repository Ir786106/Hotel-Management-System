package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Date;

public class NewCustomer extends JFrame implements ActionListener {

    RoundedTextField textFieldnumber, textFieldname, textFieldcountry, textdeposite, dateField;
    RoundedButton add, back;
    JComboBox<String> comboBox;
    JRadioButton radioButton1, radioButton2;
    JComboBox<String> choice1;

    public NewCustomer() {
        var fields = new Ui.Fields();
        fields.addRow("Document type", comboBox = new JComboBox<>(new String[]{"Passport", "ID_Card", "Driving Licence"}));
        fields.addRow("Document number", textFieldnumber = new RoundedTextField(22));
        fields.addRow("Guest name", textFieldname = new RoundedTextField(22));
        radioButton1 = new JRadioButton("Male");
        radioButton2 = new JRadioButton("Female");
        var gender = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        var group = new ButtonGroup();
        for (var option : new JRadioButton[]{radioButton1, radioButton2}) {
            group.add(option);
            gender.add(option);
        }
        fields.addRow("Gender", gender);
        fields.addRow("Issuing country", textFieldcountry = new RoundedTextField(22));
        fields.addRow("Eligible room", choice1 = new JComboBox<>());
        dateField = new RoundedTextField(22);
        dateField.setText(new Date().toString());
        dateField.setEditable(false);
        fields.addRow("Check-in time", dateField);
        fields.addRow("Deposit", textdeposite = new RoundedTextField(22));
        add = new RoundedButton("Confirm check-in");
        Ui.primary(add);
        back = new RoundedButton("Close");
        add.addActionListener(this);
        back.addActionListener(this);
        var reload = new JButton("Reload rooms");
        reload.addActionListener(event -> loadRooms(reload));
        fields.addRow("Status", status);
        fields.actions(add, reload, back);
        Ui.form(this, "Walk-in check-in", "Record the guest and select a ready, unreserved room.", fields, 740, 660, true);
        loadRooms(reload);
    }

    private final JLabel status = Ui.muted(" ");
    private boolean saving;

    private void loadRooms(JButton reload) {
        if (saving) return;
        reload.setEnabled(false);
        add.setEnabled(false);
        choice1.removeAllItems();
        status.setText("Loading eligible rooms…");
        Ui.work(this, () -> RoomSearch.find(null, true), choices -> {
            for (int index = 0; index < choices.getRowCount(); index++) {
                choice1.addItem((String) choices.getValueAt(index, 0));
            }
            add.setEnabled(choice1.getItemCount() > 0);
            status.setText(choice1.getItemCount() == 0 ? "No eligible rooms available." : "Select a room to continue.");
        }, () -> status.setText("Rooms unavailable. Check the connection and retry."),
                () -> reload.setEnabled(true));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            if (saving) return;
            String gender = radioButton1.isSelected() ? "Male" : radioButton2.isSelected() ? "Female" : null;
            String idType = (String) comboBox.getSelectedItem();
            String phone = textFieldnumber.getText();
            String name = textFieldname.getText();
            String country = textFieldcountry.getText();
            String room = (String) choice1.getSelectedItem();
            String deposit = textdeposite.getText();

            if (phone.isEmpty() || name.isEmpty() || gender == null || room == null || country.isEmpty() || deposit.isEmpty()) {
                status.setText("Complete the guest, room, and deposit fields.");
                return;
            }

            java.math.BigDecimal amount;
            try {
                amount = StayOperations.amount(deposit);
            } catch (IllegalArgumentException | ArithmeticException invalid) {
                status.setText("Enter a nonnegative deposit with up to two decimal places.");
                return;
            }
            saving = true;
            add.setEnabled(false);
            status.setText("Saving check-in…");
            Ui.work(this, () -> {
                StayOperations.registerWalkIn(idType, phone.strip(), name.strip(), gender, country.strip(), room, amount);
                return room;
            }, savedRoom -> {
                clearForm();
                choice1.removeItem(savedRoom);
                status.setText("Check-in complete for room " + savedRoom + ".");
            }, () -> status.setText("Check-in failed. Reload rooms and check the connection."), () -> {
                saving = false;
                add.setEnabled(choice1.getItemCount() > 0);
            });
        } else if (e.getSource() == back) {
            dispose();
        }
    }

    private void clearForm() {
        textFieldnumber.setText("");
        textFieldname.setText("");
        textFieldcountry.setText("");
        textdeposite.setText("");
        radioButton1.setSelected(false);
        radioButton2.setSelected(false);
        comboBox.setSelectedIndex(0);
        dateField.setText("" + new Date());
    }

    public static void main(String[] args) {
        new NewCustomer();
    }
}
