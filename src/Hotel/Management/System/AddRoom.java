package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AddRoom extends JFrame implements ActionListener {

    RoundedTextField t2, t4;
    JComboBox<String> t3, t5, t6;
    RoundedButton b1, b2;

    AddRoom() {
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 895, 490);
        panel.setBackground(new Color(218, 236, 141));
        panel.setLayout(null);
        add(panel);

        JLabel l1 = new JLabel("Add Room");
        l1.setBounds(194, 10, 169, 22);
        l1.setFont(new Font("Tahoma", Font.BOLD, 22));
        l1.setForeground(Color.BLACK);
        panel.add(l1);

        JLabel l2 = new JLabel("Room Number");
        l2.setBounds(64, 70, 169, 22);
        l2.setFont(new Font("Tahoma", Font.BOLD, 14));
        l2.setForeground(Color.BLACK);
        panel.add(l2);

        t2 = new RoundedTextField(10);
        t2.setBounds(200, 70, 180, 30);
        t2.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t2.setForeground(Color.BLACK);
        t2.setBackground(new Color(180, 200, 100));
        panel.add(t2);

        JLabel l3 = new JLabel("Availability");
        l3.setBounds(64, 110, 169, 22);
        l3.setFont(new Font("Tahoma", Font.BOLD, 14));
        l3.setForeground(Color.BLACK);
        panel.add(l3);

        t3 = new JComboBox<>(new String[]{"Available", "Occupied"});
        t3.setBounds(200, 110, 180, 30);
        t3.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t3.setForeground(Color.BLACK);
        t3.setBackground(new Color(180, 200, 100));
        panel.add(t3);

        JLabel l4 = new JLabel("Price");
        l4.setBounds(64, 150, 169, 22);
        l4.setFont(new Font("Tahoma", Font.BOLD, 14));
        l4.setForeground(Color.BLACK);
        panel.add(l4);

        t4 = new RoundedTextField(10);
        t4.setBounds(200, 150, 180, 30);
        t4.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t4.setForeground(Color.BLACK);
        t4.setBackground(new Color(180, 200, 100));
        panel.add(t4);

        JLabel l5 = new JLabel("Cleaning Status");
        l5.setBounds(64, 190, 169, 22);
        l5.setFont(new Font("Tahoma", Font.BOLD, 14));
        l5.setForeground(Color.BLACK);
        panel.add(l5);

        t5 = new JComboBox<>(new String[]{"Clean", "Dirty"});
        t5.setBounds(200, 190, 180, 30);
        t5.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t5.setForeground(Color.BLACK);
        t5.setBackground(new Color(180, 200, 100));
        panel.add(t5);

        JLabel l6 = new JLabel("Bed Type");
        l6.setBounds(64, 230, 169, 22);
        l6.setFont(new Font("Tahoma", Font.BOLD, 14));
        l6.setForeground(Color.BLACK);
        panel.add(l6);

        t6 = new JComboBox<>(new String[]{"Single Bed", "Double Bed"});
        t6.setBounds(200, 230, 180, 30);
        t6.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t6.setForeground(Color.BLACK);
        t6.setBackground(new Color(180, 200, 100));
        panel.add(t6);

        b1 = new RoundedButton("Add");
        b1.setBounds(200, 270, 85, 30);
        b1.setBackground(new Color(218, 236, 141));
        b1.setForeground(Color.BLACK);
        b1.addActionListener(this);
        panel.add(b1);

        b2 = new RoundedButton("Back");
        b2.setBounds(295, 270, 85, 30);
        b2.setBackground(new Color(184, 134, 11));
        b2.setForeground(Color.BLACK);
        b2.addActionListener(this);
        panel.add(b2);

        ImageIcon imageIcon = new ImageIcon(ClassLoader.getSystemResource("icon/roomser.png"));
        Image image = imageIcon.getImage().getScaledInstance(300, 300, Image.SCALE_DEFAULT);
        JLabel label = new JLabel(new ImageIcon(image));
        label.setBounds(500, 60, 300, 300);
        panel.add(label);

        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/back.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1300, 654, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1300, 654);
        panel.add(backgroundLabel);

        setUndecorated(true);
        setLocation(180, 100);
        setLayout(null);
        setSize(900, 500);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == b1) {
            try {
                Session.require(Accounts.Role.ADMIN);
                connection c = new connection();
                String room = t2.getText();
                String ava = (String) t3.getSelectedItem();
                String status = (String) t5.getSelectedItem();
                int price = Integer.parseInt(t4.getText());
                String type = (String) t6.getSelectedItem();

                // Check if the room already exists
                String checkQuery = "SELECT * FROM room WHERE roomnumber = ?";
                PreparedStatement checkStmt = c.connection.prepareStatement(checkQuery);
                checkStmt.setString(1, room);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(null, "Room number already exists. Please use a different room number.");
                } else {
                    // Insert new room
                    String sql = "INSERT INTO room VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement ps = c.connection.prepareStatement(sql);
                    ps.setString(1, room);
                    ps.setString(2, ava);
                    ps.setString(3, status);
                    ps.setInt(4, price);
                    ps.setString(5, type);

                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Room Successfully Added");
                    this.setVisible(false);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number for price.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage());
            }
        } else {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new AddRoom();
    }
}
