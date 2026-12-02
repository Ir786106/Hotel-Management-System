package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;

public class Login extends JFrame implements ActionListener {
    RoundedTextField textField1;
    RoundedPasswordField passwordField;
    RoundedButton b1;
    RoundedButton b2;

    public Login() {
        JLabel label = new JLabel("Login");
        label.setBounds(690, 150, 200, 100);
        label.setFont(new Font("Palatino Linotype", Font.BOLD, 40));
        label.setForeground(new Color(154, 141, 74));
        add(label);

        JLabel label1 = new JLabel("Username");
        label1.setBounds(650, 250, 200, 30);
        label1.setFont(new Font("Tahoma", Font.BOLD, 20));
        label1.setForeground(Color.WHITE);
        add(label1);

        JLabel label2 = new JLabel("Password:");
        label2.setBounds(650, 330, 150, 30);
        label2.setFont(new Font("Tahoma", Font.BOLD, 20));
        label2.setForeground(Color.WHITE);
        add(label2);

        textField1 = new RoundedTextField(20);
        textField1.setBounds(660, 290, 200, 35);
        textField1.setForeground(Color.BLACK);
        textField1.setFont(new Font("Tahoma", Font.BOLD, 15));
        textField1.setBackground(new Color(207, 201, 148));
        add(textField1);

        passwordField = new RoundedPasswordField(20);
        passwordField.setBounds(660, 370, 200, 30);
        passwordField.setForeground(Color.BLACK);
        passwordField.setFont(new Font("Tahoma", Font.PLAIN, 20));
        passwordField.setBackground(new Color(207, 201, 148));
        add(passwordField);

        b1 = new RoundedButton("Login");
        b1.setBounds(650, 430, 100, 30);
        b1.setFont(new Font("Serif", Font.BOLD, 15));
        b1.setBackground(new Color(145, 158, 65));
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        add(b1);

        b2 = new RoundedButton("Cancel");
        b2.setBounds(760, 430, 100, 30);
        b2.setFont(new Font("Serif", Font.BOLD, 15));
        b2.setBackground(new Color(145, 158, 65));
        b2.setForeground(Color.WHITE);
        b2.addActionListener(this);
        add(b2);

        // Background image
        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/Login.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1300, 654, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1300, 654);
        add(backgroundLabel);

        getContentPane().setBackground(new Color(180, 200, 100));
        setLayout(null);
        setSize(1950, 1090);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == b1) {
            SignIn.submit(this, b1, textField1, passwordField, Accounts.Role.RECEPTION, Dashboard::new);
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}
