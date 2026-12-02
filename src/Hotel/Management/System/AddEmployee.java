package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddEmployee extends JFrame implements ActionListener {
    RoundedTextField nametext, agetext, salarytext, phonetext, idtext, emailtext;
    JRadioButton radioButtonm, radioButtonf;
    JComboBox<String> comboBox;
    RoundedButton add, back;
    ButtonGroup genderGroup;

    AddEmployee() {
        JPanel panel = new JPanel();
        panel.setBounds(5, 5, 890, 490);
        panel.setLayout(null);
        panel.setBackground(new Color(180, 200, 100));
        add(panel);

        JLabel aed = new JLabel("ADD EMPLOYEE DETAILS");
        aed.setBounds(450, 24, 445, 35);
        aed.setFont(new Font("Tahoma", Font.BOLD, 31));
        aed.setForeground(Color.BLACK);
        panel.add(aed);

        JLabel name = new JLabel("NAME");
        name.setBounds(60, 30, 150, 27);
        name.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(name);
        nametext = new RoundedTextField(10);
        nametext.setBounds(200, 30, 180, 27);
        nametext.setFont(new Font("serif", Font.BOLD, 17));
        nametext.setBackground(new Color(180, 200, 100));
        panel.add(nametext);

        JLabel age = new JLabel("AGE");
        age.setBounds(60, 80, 150, 27);
        age.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(age);
        agetext = new RoundedTextField(10);
        agetext.setBounds(200, 80, 180, 27);
        agetext.setFont(new Font("serif", Font.BOLD, 17));
        agetext.setBackground(new Color(180, 200, 100));
        panel.add(agetext);

        JLabel gender = new JLabel("GENDER");
        gender.setBounds(60, 120, 150, 27);
        gender.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(gender);

        radioButtonm = new JRadioButton("MALE");
        radioButtonm.setBounds(200, 120, 85, 27);
        radioButtonm.setBackground(new Color(180, 200, 100));
        panel.add(radioButtonm);

        radioButtonf = new JRadioButton("FEMALE");
        radioButtonf.setBounds(280, 120, 100, 27);
        radioButtonf.setBackground(new Color(180, 200, 100));
        panel.add(radioButtonf);

        genderGroup = new ButtonGroup();
        genderGroup.add(radioButtonm);
        genderGroup.add(radioButtonf);

        JLabel job = new JLabel("JOB");
        job.setBounds(60, 170, 150, 27);
        job.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(job);
        comboBox = new JComboBox<>(new String[]{
                "Front Desk", "Housekeeping", "Kitchen Staff", "Room Service", "Manager", "Accountant", "Chef"
        });
        comboBox.setBounds(200, 170, 180, 30);
        comboBox.setFont(new Font("serif", Font.BOLD, 17));
        comboBox.setBackground(new Color(180, 200, 100));
        panel.add(comboBox);

        JLabel salary = new JLabel("SALARY");
        salary.setBounds(60, 220, 150, 27);
        salary.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(salary);
        salarytext = new RoundedTextField(10);
        salarytext.setBounds(200, 220, 180, 27);
        salarytext.setFont(new Font("serif", Font.BOLD, 17));
        salarytext.setBackground(new Color(180, 200, 100));
        panel.add(salarytext);

        JLabel phone = new JLabel("PHONE NO.");
        phone.setBounds(60, 270, 150, 27);
        phone.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(phone);
        phonetext = new RoundedTextField(10);
        phonetext.setBounds(200, 270, 180, 27);
        phonetext.setFont(new Font("serif", Font.BOLD, 17));
        phonetext.setBackground(new Color(180, 200, 100));
        panel.add(phonetext);

        JLabel id = new JLabel("ID CARD");
        id.setBounds(60, 320, 150, 27);
        id.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(id);
        idtext = new RoundedTextField(10);
        idtext.setBounds(200, 320, 180, 27);
        idtext.setFont(new Font("serif", Font.BOLD, 17));
        idtext.setBackground(new Color(180, 200, 100));
        panel.add(idtext);

        JLabel email = new JLabel("EMAIL");
        email.setBounds(60, 370, 150, 27);
        email.setFont(new Font("serif", Font.BOLD, 17));
        panel.add(email);
        emailtext = new RoundedTextField(10);
        emailtext.setBounds(200, 370, 180, 27);
        emailtext.setFont(new Font("serif", Font.BOLD, 17));
        emailtext.setBackground(new Color(180, 200, 100));
        panel.add(emailtext);

        add = new RoundedButton("ADD");
        add.setBounds(200, 420, 85, 30);
        add.setBackground(new Color(218, 236, 141));
        add.addActionListener(this);
        panel.add(add);

        back = new RoundedButton("BACK");
        back.setBounds(295, 420, 85, 30);
        back.setBackground(new Color(184, 134, 11));
        back.addActionListener(this);
        panel.add(back);

        ImageIcon imageIcon = new ImageIcon(ClassLoader.getSystemResource("icon/addemp.png"));
        Image image = imageIcon.getImage().getScaledInstance(300, 300, Image.SCALE_DEFAULT);
        JLabel label = new JLabel(new ImageIcon(image));
        label.setBounds(500, 100, 300, 300);
        panel.add(label);

        ImageIcon backgroundIcon = new ImageIcon(ClassLoader.getSystemResource("icon/back.gif"));
        Image backgroundImage = backgroundIcon.getImage().getScaledInstance(1300, 654, Image.SCALE_DEFAULT);
        JLabel backgroundLabel = new JLabel(new ImageIcon(backgroundImage));
        backgroundLabel.setBounds(0, 0, 1300, 654);
        panel.add(backgroundLabel);

        setUndecorated(true);
        setLocation(180, 100);
        setSize(900, 500);
        setLayout(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String name = nametext.getText();
            String age = agetext.getText();
            String salary = salarytext.getText();
            String phone = phonetext.getText();
            String id = idtext.getText();
            String email = emailtext.getText();
            String job = (String) comboBox.getSelectedItem();
            String gender = radioButtonm.isSelected() ? "Male" : radioButtonf.isSelected() ? "Female" : null;

            if (name.isEmpty() || age.isEmpty() || gender == null || job == null ||
                    salary.isEmpty() || phone.isEmpty() || id.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields");
                return;
            }

            try {
                Session.require(Accounts.Role.ADMIN);
                connection c = new connection();
                // Check if employee ID already exists
                String checkQuery = "SELECT * FROM employee WHERE id = ?";
                PreparedStatement checkStmt = c.connection.prepareStatement(checkQuery);
                checkStmt.setString(1, id);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Employee ID already exists. Please use a different ID.");
                } else {
                    // Insert new employee
                    String query = "INSERT INTO employee (name, age, gender, job, salary, phone, id, email) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    PreparedStatement pstmt = c.connection.prepareStatement(query);
                    pstmt.setString(1, name);
                    pstmt.setString(2, age);
                    pstmt.setString(3, gender);
                    pstmt.setString(4, job);
                    pstmt.setString(5, salary);
                    pstmt.setString(6, phone);
                    pstmt.setString(7, id);
                    pstmt.setString(8, email);
                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Employee Added Successfully");
                    setVisible(false);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error while saving employee: " + ex.getMessage());
            }
        } else if (e.getSource() == back) {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new AddEmployee();
    }
}
