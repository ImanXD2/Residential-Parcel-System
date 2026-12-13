package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StaffLoginGUI implements ActionListener {

    // gui attributes
    private JFrame frame = new JFrame("Residential Parcel Tracking - Staff Login");
    private JLabel lblStaffId = new JLabel("Staff ID:");
    private JTextField txtStaffId = new JTextField(15);
    private JLabel lblPassword = new JLabel("Password:");
    private JTextField txtPassword = new JTextField(15);

    private JButton btnLogin = new JButton("Login");
    private JButton btnClear = new JButton("Clear");

    private JPanel formPanel = new JPanel();
    private JPanel buttonPanel = new JPanel();

    // Show gui method
    public void createAndShowGUI() {
        frame.setSize(450, 180);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        formPanel.setLayout(new GridLayout(2, 2));
        formPanel.add(lblStaffId);
        formPanel.add(txtStaffId);
        formPanel.add(lblPassword);
        formPanel.add(txtPassword);

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnClear);

        btnLogin.addActionListener(this);
        btnClear.addActionListener(this);

        frame.add(formPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);     //shows the gui
    }

    // Event method
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLogin) {        //executes when log in button is pressed
            String id = txtStaffId.getText();
            String pass = txtPassword.getText();

            // Check id and password
            if (id.equals("S001") && pass.equals("admin123")) {
                JOptionPane.showMessageDialog(
                    null,
                    "Welcome! Login Successful.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
                frame.setVisible(false);        //hides the log in window after successful log in
            } else {
                JOptionPane.showMessageDialog(
                    null,
                    "Invalid Staff ID or Password!",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        } else if (e.getSource() == btnClear) {
            txtStaffId.setText("");
            txtPassword.setText("");
        }
    }
    // test
    public static void main(String args[]) {
        StaffLoginGUI login = new StaffLoginGUI();
        login.createAndShowGUI();
    }
}
