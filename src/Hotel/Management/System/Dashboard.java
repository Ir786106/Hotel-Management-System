package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;

public class Dashboard extends JFrame implements ActionListener {


    RoundedButton adminButton;
    RoundedButton receptionButton;

    public Dashboard() {
        super("HOTEL MANAGEMENT SYSTEM");

        // Reception Button
        receptionButton = new RoundedButton("RECEPTION");
        receptionButton.setBounds(300, 450, 140, 30);
        receptionButton.setBackground(new Color(184, 134, 11));
        receptionButton.addActionListener(this);
        add(receptionButton);

        // Admin Button
        adminButton = new RoundedButton("ADMIN");
        adminButton.setBounds(680, 450, 140, 30);
        adminButton.setBackground(new Color(184, 134, 11));
        adminButton.addActionListener(this);
        add(adminButton);

        // Admin Icon
        ImageIcon adminIcon = new ImageIcon(ClassLoader.getSystemResource("icon/boss.png"));
        Image adminImage = adminIcon.getImage().getScaledInstance(140, 160, Image.SCALE_DEFAULT);
        JLabel adminLabel = new JLabel(new ImageIcon(adminImage));
        adminLabel.setBounds(680, 280, 140, 160); // Position icon above the Admin button
        add(adminLabel);

        // Reception Icon
        ImageIcon receptionIcon = new ImageIcon(ClassLoader.getSystemResource("icon/Reception.png"));
        Image receptionImage = receptionIcon.getImage().getScaledInstance(140, 160, Image.SCALE_DEFAULT);
        JLabel receptionLabel = new JLabel(new ImageIcon(receptionImage));
        receptionLabel.setBounds(300, 280, 140, 160); // Position icon above the Reception button
        add(receptionLabel);

        // Background Image
        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/Dashboard.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1950, 1090, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1950, 1090);
        add(backgroundLabel);

        // JFrame Properties
        setLayout(null);
        setSize(1950, 1090);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exit on close
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == receptionButton) {
            new Reception();
            setVisible(false);
        } else if (e.getSource() == adminButton) {
            new Login2();
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new Dashboard();
    }
}
