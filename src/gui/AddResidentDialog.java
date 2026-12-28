package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AddResidentDialog extends JDialog {

    private final JTextField txtUserId = new JTextField(20);
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtPhone = new JTextField(20);
    private final JComboBox<String> cbBlock = new JComboBox<>(new String[] {"A", "B", "C"});
    private final JTextField txtUnit = new JTextField(20);
    private boolean confirmed = false;

    public AddResidentDialog(Window owner, String suggestedId) {
        super(owner, "Add New Resident", ModalityType.APPLICATION_MODAL);
        txtUserId.setText(suggestedId == null ? "" : suggestedId);
        buildUI(false);
    }

    public AddResidentDialog(Window owner, String[] existing) {
        super(owner, "Edit Resident", ModalityType.APPLICATION_MODAL);
        if (existing != null && existing.length >= 5) {
            txtUserId.setText(existing[0]);
            txtName.setText(existing[1]);
            txtPhone.setText(existing[2]);
            cbBlock.setSelectedItem(existing[3]);
            txtUnit.setText(existing[4]);
        }
        buildUI(true);
    }

    private void buildUI(boolean isEdit) {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblHeader = new JLabel(isEdit ? "Update Resident Information" : "Register New Resident");
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblHeader.setForeground(new Color(0, 102, 204));
        root.add(lblHeader, BorderLayout.NORTH);

        if (isEdit) {
            txtUserId.setEditable(false);
            txtUserId.setBackground(new Color(235, 235, 235));
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.add(boldLabel("User ID:"));
        form.add(txtUserId);
        form.add(boldLabel("Full Name:"));
        form.add(txtName);
        form.add(boldLabel("Phone Number:"));
        form.add(txtPhone);
        form.add(boldLabel("Block:"));
        form.add(cbBlock);
        form.add(boldLabel("Unit Number (e.g. 01-05):"));
        form.add(txtUnit);
        root.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton(isEdit ? "Save Changes" : "Add Resident");

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> {
            if (txtUserId.getText().trim().isEmpty()
                || txtName.getText().trim().isEmpty()
                || txtPhone.getText().trim().isEmpty()
                || txtUnit.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "All resident fields are required.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            confirmed = true;
            dispose();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private static JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    /*
     * Returns {userId, name, phoneNumber, block, unitNumber}, or null if cancelled.
     */
    public String[] getResidentData() {
        if (!confirmed) {
            return null;
        }
        return new String[] {
            txtUserId.getText().trim(),
            txtName.getText().trim(),
            txtPhone.getText().trim(),
            String.valueOf(cbBlock.getSelectedItem()).trim(),
            txtUnit.getText().trim()
        };
    }
}