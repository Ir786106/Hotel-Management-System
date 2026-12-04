package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class Reception extends JFrame {

    private JFrame currentOpenWindow = null;  // Track currently opened child window

    public Reception() {
        super("Hotel Management System — Reception");
        Branding.apply(this);

        // ---------------- Sidebar Panel (Left) ----------------
        JPanel panel1 = new JPanel();
        panel1.setLayout(null);
        panel1.setBounds(5, 5, 270, 820);
        panel1.setBackground(new Color(180, 200, 100, 255));
        add(panel1);

        // Sidebar Buttons
        String[] buttonNames = {
                "New Customer Form", "Room", "Department", "All Employee Info", "Customer Info",
                "Manager Info", "Check Out", "Update Room ",
                "Pick Up Service", "Search Room", "Pending Amount", "Total Income", "Reservations"
        };

        int y = 30;
        for (String name : buttonNames) {
            JButton button = new RoundedButton(name); // Your custom rounded button
            button.setBounds(30, y, 200, 30);
            button.setBackground(new Color(218, 236, 141));
            button.setForeground(Color.BLACK);
            panel1.add(button);

            button.addActionListener(e -> {
                if (currentOpenWindow != null) {
                    currentOpenWindow.dispose();
                    currentOpenWindow = null;
                }

                switch (name) {
                    case "New Customer Form" -> currentOpenWindow = new NewCustomer();
                    case "Room" -> currentOpenWindow = new Room();
                    case "Department" -> currentOpenWindow = new Department();
                    case "All Employee Info" -> currentOpenWindow = new Employee();
                    case "Customer Info" -> currentOpenWindow = new CustomerInfo();
                    case "Manager Info" -> currentOpenWindow = new ManagerInfo();
                    case "Check Out" -> currentOpenWindow = new CheckOut(); // Open CheckOut window
                    case "Update Room " -> currentOpenWindow = new UpdateCheck();
                    case "Pick Up Service" -> currentOpenWindow = new PickUp();
                    case "Search Room" -> currentOpenWindow = new SearchRoom();
                    case "Pending Amount" -> currentOpenWindow = new PendingAmount();
                    case "Total Income" -> currentOpenWindow = new TotalIncome();
                    case "Reservations" -> currentOpenWindow = new Reservations();
                }
            });

            y += 40;
        }

        // ---------------- Right Panel ----------------
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(0, 0, 1238, 820);
        panel.setOpaque(false);

        JButton btnBack = new RoundedButton("Back");
        btnBack.setBounds(770, 600, 200, 30);
        btnBack.setBackground(new Color(180, 200, 100, 255));
        btnBack.setForeground(Color.BLACK);
        btnBack.addActionListener(e -> {
            new Dashboard();
            dispose();
        });
        panel.add(btnBack);

        // ---------------- Load .GIF Background Image ----------------
        JLabel backgroundLabel = null;
        try {
            URL imageURL = ClassLoader.getSystemResource("icon/back1.gif");
            if (imageURL != null) {
                ImageIcon gifIcon = new ImageIcon(imageURL);
                backgroundLabel = new JLabel(gifIcon);
                backgroundLabel.setBounds(0, 0, 1238, 840);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ---------------- Layered Pane ----------------
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setBounds(280, 5, 1220, 800);

        if (backgroundLabel != null) {
            layeredPane.add(backgroundLabel, JLayeredPane.DEFAULT_LAYER);
        }
        layeredPane.add(panel, JLayeredPane.PALETTE_LAYER);

        add(panel1);
        add(layeredPane);

        getContentPane().setBackground(new Color(0xDAEC8D));
        setLayout(null);
        setSize(1950, 1090);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new Reception();
    }
}
