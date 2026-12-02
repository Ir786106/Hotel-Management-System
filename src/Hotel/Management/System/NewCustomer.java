package Hotel.Management.System;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Date;

public class NewCustomer extends JFrame implements ActionListener {

    RoundedTextField textFieldnumber, textFieldname, textFieldcountry, textdeposite, dateField;
    RoundedButton add, back;
    JComboBox<String> comboBox;
    JRadioButton radioButton1, radioButton2;
    Choice choice1;

    public NewCustomer() {
        setTitle("New Customer Form");
        setLayout(null);
        setSize(900, 600);
        setLocation(350, 80);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Background
        ImageIcon bgIcon = new ImageIcon(ClassLoader.getSystemResource("icon/back.gif"));
        Image bgImage = bgIcon.getImage().getScaledInstance(900, 600, Image.SCALE_DEFAULT);
        JLabel background = new JLabel(new ImageIcon(bgImage));
        background.setBounds(0, 0, 900, 600);
        setContentPane(background);
        background.setLayout(null);

        // Panel
        JPanel panel = new JPanel();
        panel.setBounds(20, 20, 860, 540);
        panel.setBackground(new Color(180, 205, 100));
        panel.setLayout(null);
        background.add(panel);

        JLabel name = new JLabel("NEW CUSTOMER FORM");
        name.setBounds(118, 11, 260, 30);
        name.setFont(new Font("Tahoma", Font.BOLD, 20));
        panel.add(name);

        JLabel labelid = new JLabel("ID:");
        labelid.setBounds(35, 60, 190, 20);
        labelid.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelid);

        comboBox = new JComboBox<>(new String[]{"Passport", "ID_Card", "Driving Licence"});
        comboBox.setBounds(271, 52, 190, 45);
        comboBox.setBackground(new Color(218, 236, 141));
        comboBox.setBorder(new RoundedBorder(10));
        panel.add(comboBox);

        JLabel labelnumber = new JLabel("Phone No:");
        labelnumber.setBounds(35, 100, 190, 20);
        labelnumber.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelnumber);

        textFieldnumber = new RoundedTextField(10);
        textFieldnumber.setBounds(271, 100, 190, 25);
        textFieldnumber.setBackground(new Color(218, 236, 141));
        panel.add(textFieldnumber);

        JLabel labelname = new JLabel("Name:");
        labelname.setBounds(35, 140, 190, 20);
        labelname.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelname);

        textFieldname = new RoundedTextField(10);
        textFieldname.setBounds(271, 140, 190, 25);
        textFieldname.setBackground(new Color(218, 236, 141));
        panel.add(textFieldname);

        JLabel labelgender = new JLabel("Gender:");
        labelgender.setBounds(35, 180, 190, 20);
        labelgender.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelgender);

        radioButton1 = new JRadioButton("Male");
        radioButton1.setBounds(271, 180, 95, 20);
        radioButton1.setBackground(new Color(218, 236, 141));
        radioButton2 = new JRadioButton("Female");
        radioButton2.setBounds(370, 180, 95, 20);
        radioButton2.setBackground(new Color(218, 236, 141));
        panel.add(radioButton1);
        panel.add(radioButton2);

        ButtonGroup bg = new ButtonGroup();
        bg.add(radioButton1);
        bg.add(radioButton2);

        JLabel labelcountry = new JLabel("Country:");
        labelcountry.setBounds(35, 220, 190, 20);
        labelcountry.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelcountry);

        textFieldcountry = new RoundedTextField(10);
        textFieldcountry.setBounds(271, 220, 190, 25);
        textFieldcountry.setBackground(new Color(218, 236, 141));
        panel.add(textFieldcountry);

        JLabel labelroom = new JLabel("Allocated Room No:");
        labelroom.setBounds(35, 260, 190, 20);
        labelroom.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelroom);

        choice1 = new Choice();
        try {
            connection conn = new connection();
            ResultSet rs = conn.statement.executeQuery("SELECT roomnumber FROM room WHERE availability = 'Available' AND cleaning_status = 'Clean'");
            while (rs.next()) {
                choice1.add(rs.getString("roomnumber"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        choice1.setBounds(271, 260, 190, 25);
        choice1.setBackground(new Color(218, 236, 141));
        panel.add(choice1);

        JLabel labelCIS = new JLabel("Checked In:");
        labelCIS.setBounds(35, 300, 190, 20);
        labelCIS.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelCIS);

        dateField = new RoundedTextField(10);
        dateField.setBounds(271, 300, 190, 25);
        dateField.setBackground(new Color(218, 236, 141));
        dateField.setText(new Date().toString());
        dateField.setEditable(false);
        panel.add(dateField);

        JLabel labelDeposite = new JLabel("Deposit:");
        labelDeposite.setBounds(35, 340, 190, 20);
        labelDeposite.setFont(new Font("Tahoma", Font.BOLD, 14));
        panel.add(labelDeposite);

        textdeposite = new RoundedTextField(10);
        textdeposite.setBounds(271, 340, 190, 25);
        textdeposite.setBackground(new Color(218, 236, 141));
        panel.add(textdeposite);

        add = new RoundedButton("Add");
        add.setBounds(271, 380, 90, 30);
        add.addActionListener(this);
        panel.add(add);

        back = new RoundedButton("Back");
        back.setBounds(365, 380, 90, 30);
        back.setBackground(new Color(184, 134, 11));
        back.addActionListener(this);
        panel.add(back);

        ImageIcon customerIcon = new ImageIcon(ClassLoader.getSystemResource("icon/customer.png"));
        Image customerImg = customerIcon.getImage().getScaledInstance(200, 200, Image.SCALE_DEFAULT);
        JLabel imgLabel = new JLabel(new ImageIcon(customerImg));
        imgLabel.setBounds(600, 150, 200, 200);
        panel.add(imgLabel);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == add) {
            String gender = radioButton1.isSelected() ? "Male" : radioButton2.isSelected() ? "Female" : null;
            String idType = (String) comboBox.getSelectedItem();
            String phone = textFieldnumber.getText();
            String name = textFieldname.getText();
            String country = textFieldcountry.getText();
            String room = choice1.getSelectedItem();
            String checkin = dateField.getText();
            String deposit = textdeposite.getText();

            if (phone.isEmpty() || name.isEmpty() || gender == null || room == null || country.isEmpty() || deposit.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields.");
                return;
            }

            try {
                StayOperations.checkIn(idType, phone.strip(), name.strip(), gender, country.strip(), room, checkin, StayOperations.amount(deposit));

                JOptionPane.showMessageDialog(null, "New customer added successfully.");
                clearForm();
            } catch (IllegalArgumentException | ArithmeticException invalid) {
                JOptionPane.showMessageDialog(this, "Enter a valid nonnegative deposit with up to two decimal places.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Check-in could not be saved. Reload rooms and check the database connection.");

            }
        } else if (e.getSource() == back) {
            setVisible(false);
        }
    }

    private void clearForm() {
        textFieldnumber.setText("");
        textFieldname.setText("");
        textFieldcountry.setText("");
        textdeposite.setText("");
        radioButton1.setSelected(false);
        radioButton2.setSelected(false);
        comboBox.setSelectedIndex(0);
        String previousRoom = choice1.getSelectedItem();
        if (previousRoom != null) choice1.remove(previousRoom);
        dateField.setText("" + new Date());
    }

    public static void main(String[] args) {
        new NewCustomer();
    }
}
