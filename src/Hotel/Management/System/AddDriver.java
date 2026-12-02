package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AddDriver extends JFrame implements ActionListener {
    private RoundedTextField nameText, ageText, companyText, carNameText, locationText, plateText, fareText;
    private JComboBox<String> genderCombo, availabilityCombo;
    private RoundedButton addBtn, backBtn, updateBtn;

    public AddDriver() {
        // Frame settings
        setUndecorated(true);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Main panel
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 890, 590);
        panel.setBackground(new Color(180, 200, 100));
        panel.setLayout(null);
        add(panel);

        // Title
        JLabel title = new JLabel("DRIVER MANAGEMENT", SwingConstants.CENTER);
        title.setBounds(0, 20, 890, 30);
        title.setFont(new Font("Tahoma", Font.BOLD, 24));
        panel.add(title);

        // Personal Details Section
        addSectionLabel(panel, "PERSONAL DETAILS", 50, 60, 350);

        // Name
        addLabelAndField(panel, "Name:", 50, 100, nameText = new RoundedTextField(10));

        // Age
        addLabelAndField(panel, "Age:", 50, 140, ageText = new RoundedTextField(10));

        // Gender
        addLabelAndCombo(panel, "Gender:", 50, 180, genderCombo = new JComboBox<>(new String[]{"Male", "Female"}));

        // Fare
        addLabelAndField(panel, "Fare (₹):", 50, 220, fareText = new RoundedTextField(10));

        // Vehicle Details Section
        addSectionLabel(panel, "VEHICLE DETAILS", 490, 60, 350);

        // Car Company
        addLabelAndField(panel, "Company:", 490, 100, companyText = new RoundedTextField(10), 640);

        // Car Name
        addLabelAndField(panel, "Car Name:", 490, 140, carNameText = new RoundedTextField(10), 640);

        // Number Plate
        addLabelAndField(panel, "Number Plate:", 490, 180, plateText = new RoundedTextField(10), 640);

        // Location
        addLabelAndField(panel, "Location:", 490, 220, locationText = new RoundedTextField(10), 640);

        // Availability
        addLabelAndCombo(panel, "Availability:", 370, 260, availabilityCombo = new JComboBox<>(new String[]{"Available", "Not Available"}), 520);

        // Buttons
        addBtn = createButton("ADD", 300, 320, new Color(218, 236, 141));
        updateBtn = createButton("UPDATE", 420, 320, new Color(184, 134, 11));
        backBtn = createButton("BACK", 540, 320, new Color(184, 134, 11));

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(backBtn);

        // Background
        ImageIcon bgIcon = new ImageIcon(ClassLoader.getSystemResource("icon/back.gif"));
        Image bgImage = bgIcon.getImage().getScaledInstance(1300, 700, Image.SCALE_DEFAULT);
        JLabel bgLabel = new JLabel(new ImageIcon(bgImage));
        bgLabel.setBounds(0, 0, 1300, 700);
        panel.add(bgLabel);

        setVisible(true);
    }

    // Helper methods for UI creation
    private void addSectionLabel(JPanel panel, String text, int x, int y, int width) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setBounds(x, y, width, 25);
        label.setFont(new Font("Tahoma", Font.BOLD, 16));
        panel.add(label);
    }

    private void addLabelAndField(JPanel panel, String labelText, int x, int y, RoundedTextField field) {
        addLabelAndField(panel, labelText, x, y, field, 200);
    }

    private void addLabelAndField(JPanel panel, String labelText, int x, int y, RoundedTextField field, int fieldX) {
        JLabel label = new JLabel(labelText);
        label.setBounds(x, y, 150, 22);
        label.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(label);

        field.setBounds(fieldX, y, 200, 25);
        field.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panel.add(field);
    }

    private void addLabelAndCombo(JPanel panel, String labelText, int x, int y, JComboBox<String> combo) {
        addLabelAndCombo(panel, labelText, x, y, combo, 200);
    }

    private void addLabelAndCombo(JPanel panel, String labelText, int x, int y, JComboBox<String> combo, int comboX) {
        JLabel label = new JLabel(labelText);
        label.setBounds(x, y, 150, 22);
        label.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(label);

        combo.setBounds(comboX, y, 200, 25);
        panel.add(combo);
    }

    private RoundedButton createButton(String text, int x, int y, Color bg) {
        RoundedButton btn = new RoundedButton(text);
        btn.setBounds(x, y, 100, 35);
        btn.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.addActionListener(this);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            addDriver();
        } else if (e.getSource() == updateBtn) {
            updateDriver();
        } else if (e.getSource() == backBtn) {
            setVisible(false);
        }
    }

    private boolean validateFields() {
        if (nameText.getText().trim().isEmpty() ||
                ageText.getText().trim().isEmpty() ||
                companyText.getText().trim().isEmpty() ||
                carNameText.getText().trim().isEmpty() ||
                plateText.getText().trim().isEmpty() ||
                locationText.getText().trim().isEmpty() ||
                fareText.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            int age = Integer.parseInt(ageText.getText().trim());
            if (age <= 0 || age > 100) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age (1-100)", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            var fare = StayOperations.amount(fareText.getText());
            if (fare.signum() <= 0) {
                JOptionPane.showMessageDialog(this, "Fare must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (IllegalArgumentException | ArithmeticException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for age and fare!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void addDriver() {
        if (!validateFields()) return;

        String sql = "INSERT INTO driver (name, age, gender, company, carname, car_number_plate, available, location, fare) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = openAdminConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, nameText.getText().trim());
            pstmt.setInt(2, Integer.parseInt(ageText.getText().trim()));
            pstmt.setString(3, genderCombo.getSelectedItem().toString());
            pstmt.setString(4, companyText.getText().trim());
            pstmt.setString(5, carNameText.getText().trim());
            pstmt.setString(6, plateText.getText().trim());
            pstmt.setString(7, availabilityCombo.getSelectedItem().toString());
            pstmt.setString(8, locationText.getText().trim());
            pstmt.setBigDecimal(9, StayOperations.amount(fareText.getText()));

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        JOptionPane.showMessageDialog(this,
                                "Driver added successfully! ID: " + id,
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                }
                clearFields();
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Driver with this number plate already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateDriver() {
        if (!validateFields()) return;

        String sql = "UPDATE driver SET name=?, age=?, gender=?, company=?, carname=?, available=?, location=?, fare=? " +
                "WHERE car_number_plate=?";

        try (Connection conn = openAdminConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nameText.getText().trim());
            pstmt.setInt(2, Integer.parseInt(ageText.getText().trim()));
            pstmt.setString(3, genderCombo.getSelectedItem().toString());
            pstmt.setString(4, companyText.getText().trim());
            pstmt.setString(5, carNameText.getText().trim());
            pstmt.setString(6, availabilityCombo.getSelectedItem().toString());
            pstmt.setString(7, locationText.getText().trim());
            pstmt.setBigDecimal(8, StayOperations.amount(fareText.getText()));
            pstmt.setString(9, plateText.getText().trim());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Driver updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "No driver found with this number plate", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private Connection openAdminConnection() throws SQLException {
        Session.require(Accounts.Role.ADMIN);
        return Database.open();
    }

    private void clearFields() {
        nameText.setText("");
        ageText.setText("");
        genderCombo.setSelectedIndex(0);
        companyText.setText("");
        carNameText.setText("");
        plateText.setText("");
        locationText.setText("");
        fareText.setText("");
        availabilityCombo.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new AddDriver();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}