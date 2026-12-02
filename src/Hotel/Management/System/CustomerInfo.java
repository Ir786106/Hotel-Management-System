package Hotel.Management.System;

import net.proteanit.sql.DbUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.sql.ResultSet;

public class CustomerInfo extends JFrame {

    // Custom rounded button class
    class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;

        public RoundedButton(String label) {
            super(label);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Serif", Font.BOLD, 15));
            setBackground(new Color(180, 200, 100));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            super.paintComponent(g2);
            g2.dispose();
        }

        @Override
        public boolean contains(int x, int y) {
            return new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 30, 30).contains(x, y);
        }
    }

    CustomerInfo() {
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 890, 590);
        panel.setBackground(new Color(180, 200, 100));
        panel.setLayout(null);
        add(panel);

        JTable table = new JTable();
        table.setForeground(Color.BLACK);
        table.setBackground(new Color(218, 236, 141));
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(10, 20, 870, 470);
        panel.add(scrollPane);

        try {
            connection conn = new connection();
            String query = "SELECT document AS 'ID', number AS 'Number', name AS 'Name', gender AS 'Gender', country AS 'Country', room AS 'Room', checkintotime AS 'Check In', checkout_time AS 'Check Out', deposit AS 'Deposit' FROM customer";
            ResultSet resultSet = conn.statement.executeQuery(query);
            table.setModel(DbUtils.resultSetToTableModel(resultSet));
        } catch (Exception e) {
            e.printStackTrace();
        }

        RoundedButton backButton = new RoundedButton("Back");
        backButton.setBounds(390, 510, 120, 30);
        backButton.setBackground(new Color(184, 134, 11));
        backButton.setForeground(Color.BLACK);
        panel.add(backButton);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });

        setUndecorated(true);
        setLayout(null);
        setLocation(300, 80);
        setSize(900, 600);
        setVisible(true);
    }

    public static void main(String[] args) {
        new CustomerInfo();
    }
}
