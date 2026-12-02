package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Budget extends JFrame implements ActionListener {

    private JComboBox<String> departmentComboBox;
    private RoundedTextField budgetField;
    private RoundedButton addButton;

    public Budget() {
        setTitle("Department Budget Manager");
        setLayout(null);
        setSize(500, 300);
        setLocation(600, 300);
        getContentPane().setBackground(new Color(180, 200, 100)); // Set background color

        JLabel heading = new JLabel("Add / Update Department Budget");
        heading.setFont(new Font("Tahoma", Font.BOLD, 20));
        heading.setBounds(70, 20, 350, 30);
        heading.setForeground(Color.BLACK);
        add(heading);

        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setBounds(50, 80, 100, 25);
        deptLabel.setForeground(Color.BLACK);
        add(deptLabel);

        String[] departments = {"Security", "Food", "Housekeeping", "Cleaning", "Electricity", "Maintenance", "Other"};
        departmentComboBox = new JComboBox<>(departments);
        departmentComboBox.setBounds(150, 80, 250, 25);
        add(departmentComboBox);

        JLabel budgetLabel = new JLabel("Budget:");
        budgetLabel.setBounds(50, 130, 100, 25);
        budgetLabel.setForeground(Color.BLACK);
        add(budgetLabel);

        budgetField = new RoundedTextField(10);
        budgetField.setBounds(150, 130, 250, 25);
        budgetField.setBackground(new Color(207, 201, 148)); // Set text field color
        add(budgetField);

        addButton = new RoundedButton("Add / Update Budget");
        addButton.setBounds(150, 180, 250, 30);
        addButton.setBackground(new Color(184, 134, 11)); // Set button color
        addButton.addActionListener(this);
        add(addButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String department = (String) departmentComboBox.getSelectedItem();
        String budgetText = budgetField.getText();

        if (budgetText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a budget amount.");
            return;
        }

        try {
            DepartmentBudget.save(department, StayOperations.amount(budgetText));
            JOptionPane.showMessageDialog(this, "Budget saved for " + department + ".");
            budgetField.setText("");
        } catch (IllegalArgumentException | ArithmeticException invalid) {
            JOptionPane.showMessageDialog(this, "Enter a valid nonnegative amount with up to two decimal places.");
        } catch (java.sql.SQLException failure) {
            JOptionPane.showMessageDialog(this, "Budget unavailable. Check permissions and the database connection.");
        }
    }

    public static void main(String[] args) {
        new Budget();
    }
}
