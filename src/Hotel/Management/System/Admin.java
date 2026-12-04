package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Admin extends JFrame implements ActionListener {
    RoundedButton add_Employee, add_Room, add_Driver, logout, budget, refunds;

    public Admin() {
        super("Hotel Management System — Administration");
        Branding.apply(this);

        JLabel titleLabel = new JLabel("Admin");
        titleLabel.setBounds(570, 90, 200, 100);
        titleLabel.setFont(new Font("Palatino Linotype", Font.BOLD, 60));
        titleLabel.setForeground(new Color(136, 124, 48));
        add(titleLabel);

        // Create buttons
        add_Employee = new RoundedButton("ADD EMPLOYEE");
        add_Room = new RoundedButton("ADD ROOM");
        add_Driver = new RoundedButton("ADD DRIVER");
        budget = new RoundedButton("BUDGET");
        refunds = new RoundedButton("FOLIO REFUNDS");
        logout = new RoundedButton("LOGOUT");

        // Set button properties
        styleButton(add_Employee);
        styleButton(add_Room);
        styleButton(add_Driver);
        styleButton(budget);
        styleButton(refunds);
        styleButton(logout);

        // Set button bounds
        add_Employee.setBounds(250, 230, 200, 50);
        add_Room.setBounds(250, 310, 200, 50);
        add_Driver.setBounds(250, 390, 200, 50);
        budget.setBounds(250, 470, 200, 50);
        refunds.setBounds(250, 550, 200, 50);
        logout.setBounds(1070, 600, 190, 30);

        // Add action listeners
        add_Employee.addActionListener(this);
        add_Room.addActionListener(this);
        add_Driver.addActionListener(this);
        budget.addActionListener(this);
        refunds.addActionListener(this);
        logout.addActionListener(this);

        // Add buttons to the frame
        add(add_Employee);
        add(add_Room);
        add(add_Driver);
        add(budget);
        add(refunds);
        add(logout);

        // Background image
        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/Admin.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1300, 654, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1300, 654);
        add(backgroundLabel);

        getContentPane().setBackground(new Color(180, 200, 100, 255));
        setLayout(null);
        setSize(1950, 1090);
        setVisible(true);
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(218, 236, 141));
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Tahoma", Font.BOLD, 15));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add_Employee) {
            new AddEmployee();
        } else if (e.getSource() == add_Room) {
            new AddRoom();
        } else if (e.getSource() == add_Driver) {
            new AddDriver();
        } else if (e.getSource() == budget) {
            new Budget(); // You must create a 'Budget' class
        } else if (e.getSource() == refunds) {
            if (Session.hasRole(Accounts.Role.ADMIN)) new RefundWindow();
        } else if (e.getSource() == logout) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Session.signOut();
                for (Window window : Window.getWindows()) window.dispose();
                new Login();
                setVisible(false);
            }
        }
    }

    public static void main(String[] args) {
        new Admin();
    }
}
