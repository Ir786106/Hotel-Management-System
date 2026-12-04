package Hotel.Management.System;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AddDriver extends JFrame implements ActionListener {
    private RoundedTextField nameText, ageText, companyText, carNameText, locationText, plateText, fareText;
    private JComboBox<String> genderCombo, availabilityCombo;
    private RoundedButton addBtn, backBtn, updateBtn;

    public AddDriver() {
        var fields = new Ui.Fields();
        fields.addRow("Full name", nameText = new RoundedTextField(22));
        fields.addRow("Age", ageText = new RoundedTextField(22));
        fields.addRow("Gender", genderCombo = new JComboBox<>(new String[]{"Male", "Female"}));
        fields.addRow("Company", companyText = new RoundedTextField(22));
        fields.addRow("Car name", carNameText = new RoundedTextField(22));
        fields.addRow("Number plate", plateText = new RoundedTextField(22));
        fields.addRow("Location", locationText = new RoundedTextField(22));
        fields.addRow("Fare", fareText = new RoundedTextField(22));
        fields.addRow("Availability", availabilityCombo = new JComboBox<>(new String[]{"Available", "Not Available"}));
        addBtn = new RoundedButton("Add driver");
        updateBtn = new RoundedButton("Update by plate");
        backBtn = new RoundedButton("Close");
        for (var button : new RoundedButton[]{addBtn, updateBtn, backBtn}) button.addActionListener(this);
        fields.actions(addBtn, updateBtn, backBtn);
        Ui.form(this, "Manage drivers", "Add a driver or update the record matching the vehicle plate.", fields, 690, 670, true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            saveDriver(false);
        } else if (e.getSource() == updateBtn) {
            saveDriver(true);
        } else if (e.getSource() == backBtn) {
            dispose();
        }
    }

    private boolean validateFields() {
        if (nameText.getText().trim().isEmpty() ||
                ageText.getText().trim().isEmpty() ||
                companyText.getText().trim().isEmpty() ||
                carNameText.getText().trim().isEmpty() ||
                plateText.getText().trim().isEmpty() ||
                locationText.getText().trim().isEmpty() ||
                fareText.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            int age = Integer.parseInt(ageText.getText().trim());
            if (age <= 0 || age > 100) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age (1-100)", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            var fare = StayOperations.amount(fareText.getText());
            if (fare.signum() <= 0) {
                JOptionPane.showMessageDialog(this, "Fare must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (IllegalArgumentException | ArithmeticException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for age and fare!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private record Driver(String name, int age, String gender, String company, String car,
                          String plate, String availability, String location, java.math.BigDecimal fare) {}

    private void saveDriver(boolean editing) {
        if (!validateFields()) return;
        var driver = new Driver(nameText.getText().strip(), Integer.parseInt(ageText.getText().strip()),
                (String) genderCombo.getSelectedItem(), companyText.getText().strip(), carNameText.getText().strip(),
                plateText.getText().strip(), (String) availabilityCombo.getSelectedItem(),
                locationText.getText().strip(), StayOperations.amount(fareText.getText()));
        addBtn.setEnabled(false);
        updateBtn.setEnabled(false);
        Ui.work(this, () -> persist(driver, editing), message -> {
            JOptionPane.showMessageDialog(this, message);
            if (message.startsWith("Driver ")) clearFields();
        }, () -> JOptionPane.showMessageDialog(this, "Driver could not be saved. Check the database connection and permissions."),
                () -> {
                    addBtn.setEnabled(true);
                    updateBtn.setEnabled(true);
                });
    }

    private String persist(Driver driver, boolean editing) throws SQLException {
        Session.require(Accounts.Role.ADMIN);
        String sql = editing
                ? "UPDATE driver SET name=?, age=?, gender=?, company=?, carname=?, available=?, location=?, fare=? WHERE car_number_plate=?"
                : "INSERT INTO driver (name, age, gender, company, carname, available, location, fare, car_number_plate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (var db = Database.open(); var statement = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, driver.name());
            statement.setInt(2, driver.age());
            statement.setString(3, driver.gender());
            statement.setString(4, driver.company());
            statement.setString(5, driver.car());
            statement.setString(6, driver.availability());
            statement.setString(7, driver.location());
            statement.setBigDecimal(8, driver.fare());
            statement.setString(9, driver.plate());
            int count = statement.executeUpdate();
            if (editing) return count == 0 ? "No driver matches this number plate." : "Driver updated.";
            try (var keys = statement.getGeneratedKeys()) {
                return keys.next() ? "Driver added. Reference " + keys.getLong(1) + "." : "Driver added.";
            }
        } catch (SQLIntegrityConstraintViolationException duplicate) {
            return "A driver with this plate already exists.";
        }
    }

    private void clearFields() {
        nameText.setText("");
        ageText.setText("");
        genderCombo.setSelectedIndex(0);
        companyText.setText("");
        carNameText.setText("");
        plateText.setText("");
        locationText.setText("");
        fareText.setText("");
        availabilityCombo.setSelectedIndex(0);
    }

    public static void main(String[] args) { Splash.main(args); }
}
