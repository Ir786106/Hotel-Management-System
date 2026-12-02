package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.ResultSet;
import net.proteanit.sql.DbUtils;

public class Department extends JFrame {

    JTable table;

    public Department() {
        setTitle("Department Budget");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null); // center on screen
        setLayout(null);

        // Set background for the JFrame's content pane
        getContentPane().setBackground(new Color(180, 200, 100));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(180, 200, 100));  // panel background same as frame bg
        panel.setBounds(50, 30, 900, 500);
        panel.setLayout(null);
        add(panel);

        // Labels for columns
        JLabel label1 = new JLabel("Department");
        label1.setBounds(180, 10, 150, 25);
        label1.setForeground(Color.BLACK);
        label1.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(label1);

        JLabel label2 = new JLabel("Budget");
        label2.setBounds(500, 10, 150, 25);
        label2.setForeground(Color.BLACK);
        label2.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(label2);

        // Table setup
        table = new JTable();
        table.setBackground(new Color(218, 236, 141));  // distinct table bg color
        table.setForeground(Color.BLACK);
        table.setFont(new Font("Tahoma", Font.PLAIN, 14));
        table.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 50, 800, 350);
        // Set viewport background to match table background
        scrollPane.getViewport().setBackground(new Color(218, 236, 141));
        panel.add(scrollPane);

        // Back Button
        JButton btnBack = new RoundedButton("Back");
        btnBack.setBounds(390, 420, 120, 30);
        btnBack.setBackground(Color.BLACK);
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnBack.addActionListener((ActionEvent e) -> setVisible(false));
        panel.add(btnBack);

        loadDepartmentData();

        setVisible(true);
    }

    private void loadDepartmentData() {
        try {
            connection conn = new connection();
            String query = "SELECT * FROM department";
            ResultSet resultSet = conn.statement.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(resultSet));
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading department data.");
        }
    }

    public static void main(String[] args) {
        new Department();
    }
}
