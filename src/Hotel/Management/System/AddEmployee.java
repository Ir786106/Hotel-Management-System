package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AddEmployee extends JFrame implements ActionListener {
    RoundedTextField nametext, agetext, salarytext, phonetext, idtext, emailtext;
    JRadioButton radioButtonm, radioButtonf;
    JComboBox<String> comboBox;
    RoundedButton add, back;
    ButtonGroup genderGroup;

    AddEmployee() {
        var fields = new Ui.Fields();
        fields.addRow("Full name", nametext = new RoundedTextField(22));
        fields.addRow("Age", agetext = new RoundedTextField(22));
        radioButtonm = new JRadioButton("Male");
        radioButtonf = new JRadioButton("Female");
        var gender = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        genderGroup = new ButtonGroup();
        for (var option : new JRadioButton[]{radioButtonm, radioButtonf}) {
            genderGroup.add(option);
            gender.add(option);
        }
        fields.addRow("Gender", gender);
        fields.addRow("Job", comboBox = new JComboBox<>(new String[]{
                "Front Desk", "Housekeeping", "Kitchen Staff", "Room Service", "Manager", "Accountant", "Chef"}));
        fields.addRow("Salary", salarytext = new RoundedTextField(22));
        fields.addRow("Phone number", phonetext = new RoundedTextField(22));
        fields.addRow("ID card", idtext = new RoundedTextField(22));
        fields.addRow("Email", emailtext = new RoundedTextField(22));
        add = new RoundedButton("Add employee");
        back = new RoundedButton("Close");
        add.addActionListener(this);
        back.addActionListener(this);
        fields.actions(add, back);
        Ui.form(this, "Add employee", "Create a staff record for the hotel.", fields, 660, 625, true);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == back) {
            dispose();
            return;
        }
        String gender = radioButtonm.isSelected() ? "Male" : radioButtonf.isSelected() ? "Female" : "";
        String[] values = {nametext.getText(), agetext.getText(), gender, (String) comboBox.getSelectedItem(),
                salarytext.getText(), phonetext.getText(), idtext.getText(), emailtext.getText()};
        if (java.util.Arrays.stream(values).anyMatch(String::isBlank)) {
            JOptionPane.showMessageDialog(this, "Complete every employee field.");
            return;
        }
        add.setEnabled(false);
        Ui.work(this, () -> {
            Session.require(Accounts.Role.ADMIN);
            try (var db = Database.open(); var insert = db.prepareStatement(
                    "INSERT INTO employee (name, age, gender, job, salary, phone, id, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                for (int index = 0; index < values.length; index++) insert.setString(index + 1, values[index]);
                insert.executeUpdate();
                return true;
            } catch (java.sql.SQLIntegrityConstraintViolationException duplicate) {
                return false;
            }
        }, saved -> {
            if (saved) {
                JOptionPane.showMessageDialog(this, "Employee added.");
                dispose();
            } else JOptionPane.showMessageDialog(this, "Employee ID already exists.");
        }, () -> JOptionPane.showMessageDialog(this, "Employee could not be saved. Check the values and database connection."),
                () -> add.setEnabled(true));
    }

    public static void main(String[] args) {
        new AddEmployee();
    }
}
