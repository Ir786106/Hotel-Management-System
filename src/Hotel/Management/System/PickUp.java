package Hotel.Management.System;

import net.proteanit.sql.DbUtils;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.ResultSet;

public class PickUp extends JFrame {

    public PickUp() {
        // Main Panel Setup
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(180, 200, 100));
        panel.setBounds(5, 5, 890, 590);
        add(panel);

        // Main Heading
        JLabel title = new JLabel("PICKUP SERVICE", SwingConstants.CENTER);
        title.setBounds(0, 20, 890, 30);
        title.setFont(new Font("Tahoma", Font.BOLD, 24));
        title.setForeground(Color.BLACK);
        panel.add(title);

        // Filter Section
        JPanel filterPanel = new JPanel();
        filterPanel.setBounds(50, 70, 790, 60);
        filterPanel.setBackground(new Color(180, 200, 100, 150));
        filterPanel.setLayout(null);
        panel.add(filterPanel);

        JLabel carTypeLabel = new JLabel("Filter by Car Type:");
        carTypeLabel.setBounds(50, 20, 150, 20);
        carTypeLabel.setFont(new Font("Tahoma", Font.BOLD, 14));
        filterPanel.add(carTypeLabel);

        JComboBox<String> carTypeCombo = new JComboBox<>();
        carTypeCombo.setBounds(200, 20, 200, 25);
        carTypeCombo.setFont(new Font("Tahoma", Font.PLAIN, 14));
        filterPanel.add(carTypeCombo);

        // Populate car types
        try {
            connection conn = new connection();
            ResultSet rs = conn.statement.executeQuery("SELECT DISTINCT carname FROM driver");
            carTypeCombo.addItem("All Cars");
            while (rs.next()) {
                carTypeCombo.addItem(rs.getString("carname"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Table Setup
        JTable driverTable = new JTable();
        driverTable.setBackground(new Color(218, 236, 141));
        driverTable.setForeground(Color.BLACK);
        driverTable.setFont(new Font("Tahoma", Font.PLAIN, 12));
        driverTable.setRowHeight(25);
        driverTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Customize table header
        JTableHeader header = driverTable.getTableHeader();
        header.setBackground(new Color(180, 200, 100));
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Tahoma", Font.BOLD, 14));

        // Scroll Pane for Table
        JScrollPane scrollPane = new JScrollPane(driverTable);
        scrollPane.setBounds(50, 150, 790, 300);
        panel.add(scrollPane);

        // Load all drivers initially
        loadDriverData(driverTable, null);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 470, 790, 60);
        buttonPanel.setBackground(new Color(180, 200, 100, 150));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 15));
        panel.add(buttonPanel);

        // Display Button
        RoundedButton displayBtn = new RoundedButton("DISPLAY");
        displayBtn.setPreferredSize(new Dimension(120, 30));
        displayBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        displayBtn.setBackground(new Color(218, 236, 141));
        buttonPanel.add(displayBtn);

        displayBtn.addActionListener(e -> {
            String selectedCar = (String) carTypeCombo.getSelectedItem();
            loadDriverData(driverTable, "All Cars".equals(selectedCar) ? null : selectedCar);
        });

        // Back Button
        RoundedButton backBtn = new RoundedButton("BACK");
        backBtn.setPreferredSize(new Dimension(120, 30));
        backBtn.setFont(new Font("Tahoma", Font.BOLD, 14));
        backBtn.setBackground(new Color(184, 134, 11));
        buttonPanel.add(backBtn);

        backBtn.addActionListener(e -> setVisible(false));

        // Background Image
        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/back.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1300, 700, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1300, 700);
        panel.add(backgroundLabel);

        // Frame Settings
        setUndecorated(true);
        setLayout(null);
        setLocation(300, 90);
        setSize(900, 600);
        setVisible(true);
    }

    private void loadDriverData(JTable table, String car) {
        String sql = "SELECT name, age, gender, company, carname, available, location, fare FROM driver"
                + (car == null ? "" : " WHERE carname = ?");
        try (var db = Database.open(); var query = db.prepareStatement(sql)) {
            if (car != null) query.setString(1, car);
            try (var rows = query.executeQuery()) {
                table.setModel(DbUtils.resultSetToTableModel(rows));
            }

            // Center-align all columns
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }

            // Set optimal column widths
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            int[] columnWidths = {120, 50, 80, 120, 120, 80, 150, 80};
            for (int i = 0; i < columnWidths.length && i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Driver data is unavailable.");
        }
    }

    public static void main(String[] args) {
        new PickUp();
    }
}