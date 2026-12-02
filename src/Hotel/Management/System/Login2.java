package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;

public class Login2 extends JFrame implements ActionListener {
    RoundedTextField textField1;
    RoundedPasswordField passwordField;
    RoundedButton b1;
    RoundedButton b2;

    public Login2() {
        setTitle("Hotel Management System - Login");
        setSize(1300, 654);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Load background image from resources
        ImageIcon bgIcon = new ImageIcon(getClass().getClassLoader().getResource("icon/Login.gif"));
        Image backgroundImage = bgIcon.getImage();

        // Create a custom JPanel that paints the background image
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(null);
        setContentPane(backgroundPanel);

        // Labels
        JLabel label = new JLabel("Login");
        label.setBounds(690, 170, 200, 100);
        label.setFont(new Font("Palatino Linotype", Font.BOLD, 40));
        label.setForeground(new Color(154, 141, 74));
        backgroundPanel.add(label);

        JLabel label1 = new JLabel("Username");
        label1.setBounds(650, 250, 200, 30);
        label1.setFont(new Font("Tahoma", Font.BOLD, 20));
        label1.setForeground(Color.WHITE);
        backgroundPanel.add(label1);

        JLabel label2 = new JLabel("Password:");
        label2.setBounds(650, 330, 150, 30);
        label2.setFont(new Font("Tahoma", Font.BOLD, 20));
        label2.setForeground(Color.WHITE);
        backgroundPanel.add(label2);

        // Input fields
        textField1 = new RoundedTextField(20);
        textField1.setBounds(660, 290, 200, 30);
        textField1.setFont(new Font("Tahoma", Font.BOLD, 20));
        textField1.setBackground(new Color(207, 201, 148));
        backgroundPanel.add(textField1);

        passwordField = new RoundedPasswordField(20);
        passwordField.setBounds(660, 370, 200, 30);
        passwordField.setForeground(Color.BLACK);
        passwordField.setFont(new Font("Tahoma", Font.PLAIN, 20));
        passwordField.setBackground(new Color(207, 201, 148));
        backgroundPanel.add(passwordField);

        // Buttons
        b1 = new RoundedButton("Login");
        b1.setBounds(650, 430, 100, 30);
        b1.setFont(new Font("Serif", Font.BOLD, 15));
        b1.setBackground(new Color(145, 158, 65));
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        backgroundPanel.add(b1);

        b2 = new RoundedButton("Cancel");
        b2.setBounds(760, 430, 100, 30);
        b2.setFont(new Font("Serif", Font.BOLD, 15));
        b2.setBackground(new Color(145, 158, 65));
        b2.setForeground(Color.WHITE);
        b2.addActionListener(this);
        backgroundPanel.add(b2);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == b1) {
            SignIn.submit(this, b1, textField1, passwordField, Accounts.Role.ADMIN, Admin::new);
        } else if (e.getSource() == b2) {
            new Dashboard();
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new Login2();
    }
}
