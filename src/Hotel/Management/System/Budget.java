package Hotel.Management.System;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Budget extends JFrame implements ActionListener {

    private JComboBox<String> departmentComboBox;
    private RoundedTextField budgetField;
    private RoundedButton addButton;

    public Budget() {
        var fields = new Ui.Fields();
        String[] departments = {"Security", "Food", "Housekeeping", "Cleaning", "Electricity", "Maintenance", "Other"};
        fields.addRow("Department", departmentComboBox = new JComboBox<>(departments));
        fields.addRow("Budget amount", budgetField = new RoundedTextField(22));
        addButton = new RoundedButton("Save budget");
        addButton.addActionListener(this);
        fields.actions(addButton);
        Ui.form(this, "Department budgets", "Set or update a department’s budget.", fields, 580, 360, true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String department = (String) departmentComboBox.getSelectedItem();
        String budgetText = budgetField.getText();

        if (budgetText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a budget amount.");
            return;
        }

        java.math.BigDecimal amount;
        try {
            amount = StayOperations.amount(budgetText);
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            JOptionPane.showMessageDialog(this, "Enter a valid nonnegative amount with up to two decimal places.");
            return;
        }
        addButton.setEnabled(false);
        Ui.work(this, () -> {
            DepartmentBudget.save(department, amount);
            return department;
        }, saved -> {
            JOptionPane.showMessageDialog(this, "Budget saved for " + saved + ".");
            if (budgetField.getText().equals(budgetText)) budgetField.setText("");
        }, () -> JOptionPane.showMessageDialog(this, "Budget unavailable. Check permissions and the database connection."),
                () -> addButton.setEnabled(true));
    }

    public static void main(String[] args) {
        new Budget();
    }
}
