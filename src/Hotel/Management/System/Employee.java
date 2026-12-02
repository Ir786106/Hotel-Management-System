package Hotel.Management.System;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;

public class Employee extends JFrame {

    public Employee() {
        setLayout(null);
        setLocation(287, 70);
        setSize(1000, 600);
        setUndecorated(true);

        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 990, 590);
        panel.setBackground(new Color(180, 200, 100));
        panel.setLayout(null);
        add(panel);

        JTable table = new JTable();
        table.setBounds(10, 34, 980, 450);
        table.setForeground(Color.BLACK);
        table.setBackground(new Color(180, 200, 100));
        panel.add(table);

        try (connection conn = new connection()) {
            String query = "SELECT name, age, gender, job, NULL AS salary, phone, NULL AS id, email FROM employee ORDER BY name LIMIT 500";
            // Directly use public 'statement' from connection class
            ResultSet resultSet = conn.statement.executeQuery(query);
            table.setModel(ResultTables.read(resultSet));
            resultSet.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        JButton back = new RoundedButton("Back");
        back.setBounds(350, 500, 120, 30);
        back.setBackground(new Color(184, 134, 11));
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        panel.add(back);
        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });

        // Column labels
        JLabel name = new JLabel("Name");
        name.setBounds(30, 11, 90, 19);
        name.setForeground(Color.BLACK);
        name.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(name);

        JLabel age = new JLabel("AGE");
        age.setBounds(159, 11, 90, 19);
        age.setForeground(Color.BLACK);
        age.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(age);

        JLabel gender = new JLabel("Gender");
        gender.setBounds(273, 11, 90, 19);
        gender.setForeground(Color.BLACK);
        gender.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(gender);

        JLabel job = new JLabel("Job");
        job.setBounds(416, 11, 90, 19);
        job.setForeground(Color.BLACK);
        job.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(job);

        JLabel salary = new JLabel("Salary");
        salary.setBounds(536, 11, 90, 19);
        salary.setForeground(Color.BLACK);
        salary.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(salary);

        JLabel phone = new JLabel("Phone");
        phone.setBounds(656, 11, 90, 19);
        phone.setForeground(Color.BLACK);
        phone.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(phone);

        JLabel idCard = new JLabel("ID_Card");
        idCard.setBounds(786, 11, 90, 19);
        idCard.setForeground(Color.BLACK);
        idCard.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(idCard);

        JLabel gmail = new JLabel("Gmail");
        gmail.setBounds(896, 11, 90, 19);
        gmail.setForeground(Color.BLACK);
        gmail.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(gmail);

        setVisible(true);
    }

    public static void main(String[] args) {
        new Employee();
    }
}
