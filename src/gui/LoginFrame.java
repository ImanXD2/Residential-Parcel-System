package gui;

import model.Staff;
import service.ParcelManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame implements ActionListener {

    // -------------------------------------------------------------------------
    // Backend Field (passed in from Main)
    // -------------------------------------------------------------------------

    private ParcelManager manager;      // Shared business-logic object

    // -------------------------------------------------------------------------
    // GUI Attributes
    // -------------------------------------------------------------------------

    private JLabel lblStaffId = new JLabel("Staff ID:");
    private JTextField txtStaffId = new JTextField(15);
    private JLabel lblPassword = new JLabel("Password:");
    private JTextField txtPassword = new JTextField(15);

    private JButton btnLogin = new JButton("Login");
    private JButton btnClear = new JButton("Clear");

    private JPanel formPanel = new JPanel();
    private JPanel buttonPanel = new JPanel();

    // -------------------------------------------------------------------------
    // Constructor & UI Builder
    // -------------------------------------------------------------------------

    public LoginFrame(ParcelManager manager) {
        super("Residential Parcel Tracking - Staff Login");
        this.manager = manager;

        // 2 rows x 2 cols: label + input
        formPanel.setLayout(new GridLayout(2, 2));
        formPanel.add(lblStaffId);
        formPanel.add(txtStaffId);
        formPanel.add(lblPassword);
        formPanel.add(txtPassword);

        // Button row
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnClear);

        btnLogin.addActionListener(this);   // Login button triggers handleLogin()
        btnClear.addActionListener(this);   // Clear button empties the fields

        add(formPanel, BorderLayout.CENTER);    // Form in the center
        add(buttonPanel, BorderLayout.SOUTH);   // Buttons at the bottom

        setSize(450, 180);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // Show the login window
    public void createAndShowGUI() {
        setVisible(true);
    }

    // -------------------------------------------------------------------------
    // Event Method
    // -------------------------------------------------------------------------

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLogin) {        // Executes when Login button is pressed
            handleLogin();
        } else if (e.getSource() == btnClear) {
            txtStaffId.setText("");
            txtPassword.setText("");
        }
    }

    // -------------------------------------------------------------------------
    // Login Handler: verify through ParcelManager, then open the dashboard
    // -------------------------------------------------------------------------

    private void handleLogin() {
        String id = txtStaffId.getText().trim();
        String pass = txtPassword.getText();

        // Ask ParcelManager to verify the Staff ID and password
        Staff staff = manager.authenticateStaff(id, pass);

        if (staff != null) {
            // Close the login window and open the dashboard
            dispose();
            MainDashboardFrame dashboard = new MainDashboardFrame(manager, staff);
            dashboard.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Invalid Staff ID or Password!",
                "Login Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -------------------------------------------------------------------------
    // Standalone Test Runner
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // Run Swing UI setup on the Event Dispatch Thread
            ParcelManager manager = new ParcelManager();
            new LoginFrame(manager).createAndShowGUI();
        });
    }
}
