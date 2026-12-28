package gui;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CollectPanel extends JPanel {

    private static final Color READONLY_BG = new Color(235, 235, 235);
    private static final Color ACCENT_BLUE = new Color(0, 102, 204);
    private static final Color STATUS_OVERDUE = new Color(185, 28, 28);
    private static final Color STATUS_COLLECTED = new Color(22, 101, 52);
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // Demo placeholder matching data/parcels.csv and data/residents.csv
    private static class DemoParcel {
        final String trackingNumber;
        final String courierName;
        final String recipientName;
        final String recipientPhone;
        final String blockUnit;
        final String arrivalTime;
        String collectionTime;
        String status;
        final String slotId;
        String handledBy;
        String collectorName;
        String collectorContact;

        DemoParcel(String trackingNumber, String courierName, String recipientName,
                String recipientPhone, String blockUnit, String arrivalTime,
                String collectionTime, String status, String slotId,
                String handledBy, String collectorName, String collectorContact) {
            this.trackingNumber = trackingNumber;
            this.courierName = courierName;
            this.recipientName = recipientName;
            this.recipientPhone = recipientPhone;
            this.blockUnit = blockUnit;
            this.arrivalTime = arrivalTime;
            this.collectionTime = collectionTime;
            this.status = status;
            this.slotId = slotId;
            this.handledBy = handledBy;
            this.collectorName = collectorName;
            this.collectorContact = collectorContact;
        }
    }

    private final Map<String, DemoParcel> demoParcels = new LinkedHashMap<>();
    private DemoParcel activeParcel;

    private final JTextField txtTracking = new JTextField();
    private final JTextField txtRecipient = readOnlyField();
    private final JTextField txtBlockUnit = readOnlyField();
    private final JTextField txtCourier = readOnlyField();
    private final JTextField txtShelfSlot = readOnlyField();
    private final JTextField txtArrivalTime = readOnlyField();
    private final JTextField txtRegisteredPhone = readOnlyField();
    private final JTextField txtStatus = readOnlyField();
    private final JTextField txtVerifyPhone = new JTextField();

    private final JButton btnConfirm = new JButton("Confirm Collection / Handover");
    private final JLabel lblFeedback = new JLabel(" ");

    public CollectPanel() {
        loadDemoData();
        buildUI();
        setVerificationEnabled(false);
    }

    private void loadDemoData() {
        demoParcels.put("TRK1001", new DemoParcel(
                "TRK1001", "J&T Express", "Fazikri", "011-2233445",
                "Block A / 01-05", "2026-12-06T14:30:00", "", "STORED",
                "S-A1", "ST001", "", ""));
        demoParcels.put("TRK1002", new DemoParcel(
                "TRK1002", "PosLaju", "Fauzan", "012-3344556",
                "Block A / 02-10", "2026-11-25T10:15:00", "", "OVERDUE",
                "S-A2", "ST001", "", ""));
        demoParcels.put("TRK1003", new DemoParcel(
                "TRK1003", "Shopee Express", "Hairell", "013-4455667",
                "Block B / 03-02", "2026-12-01T09:00:00", "2026-12-02T17:20:00", "COLLECTED",
                "S-B1", "ST002", "Hairell Hanafi", "013-4455667"));
    }

    private void buildUI() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Header
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTitle = new JLabel("Parcel Collection & Handover");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblDemoNote = new JLabel("Demo mode (data/parcels.csv sample records)");
        lblDemoNote.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblDemoNote.setForeground(Color.GRAY);
        titleRow.add(lblTitle, BorderLayout.WEST);
        titleRow.add(lblDemoNote, BorderLayout.EAST);
        add(titleRow);
        add(Box.createRigidArea(new Dimension(0, 10)));

        // Section 1: Tracking Lookup
        JPanel lookupPanel = new JPanel(new BorderLayout(0, 3));
        lookupPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        lookupPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel lookupHeader = new JPanel(new BorderLayout());
        lookupHeader.add(boldLabel("Tracking Number"), BorderLayout.WEST);
        lookupHeader.add(hintLabel("*Try TRK1001 (STORED), TRK1002 (OVERDUE), or TRK1003 (COLLECTED)"),
                BorderLayout.EAST);

        JPanel lookupInputRow = new JPanel(new BorderLayout(8, 0));
        JButton btnFind = new JButton("Find Parcel");
        JButton btnClear = new JButton("Clear");
        JPanel lookupBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        lookupBtns.add(btnFind);
        lookupBtns.add(btnClear);

        lookupInputRow.add(txtTracking, BorderLayout.CENTER);
        lookupInputRow.add(lookupBtns, BorderLayout.EAST);

        lookupPanel.add(lookupHeader, BorderLayout.NORTH);
        lookupPanel.add(lookupInputRow, BorderLayout.CENTER);
        add(lookupPanel);

        add(Box.createRigidArea(new Dimension(0, 12)));
        addDivider();

        // Section 2: Parcel Details (Read-Only)
        JLabel lblDetailsHeader = boldLabel("Parcel Details");
        lblDetailsHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(lblDetailsHeader);
        add(Box.createRigidArea(new Dimension(0, 6)));

        JPanel detailsGrid = new JPanel(new GridLayout(4, 2, 12, 8));
        detailsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        detailsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailsGrid.add(labeledField("Recipient", txtRecipient));
        detailsGrid.add(labeledField("Block / Unit", txtBlockUnit));
        detailsGrid.add(labeledField("Courier", txtCourier));
        detailsGrid.add(labeledField("Shelf Slot", txtShelfSlot));
        detailsGrid.add(labeledField("Arrival Time (ISO-8601)", txtArrivalTime));
        detailsGrid.add(labeledField("Registered Phone", txtRegisteredPhone));
        detailsGrid.add(labeledField("Current Status", txtStatus));
        detailsGrid.add(new JPanel()); // spacer

        add(detailsGrid);
        add(Box.createRigidArea(new Dimension(0, 12)));
        addDivider();

        // Section 3: Resident Phone Verification
        JPanel verifyRow = new JPanel(new BorderLayout(0, 3));
        verifyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        verifyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel verifyHeader = new JPanel(new BorderLayout());
        verifyHeader.add(boldLabel("Verify Resident Phone Number"), BorderLayout.WEST);
        verifyHeader.add(hintLabel("*Must match the registered resident phone before release"), BorderLayout.EAST);
        verifyRow.add(verifyHeader, BorderLayout.NORTH);
        verifyRow.add(txtVerifyPhone, BorderLayout.CENTER);
        add(verifyRow);

        add(Box.createRigidArea(new Dimension(0, 16)));

        // Action Button & Feedback (wrapped so BoxLayout alignment stays uniform)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnConfirm.setEnabled(false);
        actionPanel.add(btnConfirm);
        add(actionPanel);

        add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel feedbackPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        feedbackPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        feedbackPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFeedback.setFont(new Font("SansSerif", Font.BOLD, 12));
        feedbackPanel.add(lblFeedback);
        add(feedbackPanel);

        // Event wiring
        btnFind.addActionListener(e -> loadTracking(txtTracking.getText().trim()));
        txtTracking.addActionListener(e -> loadTracking(txtTracking.getText().trim()));
        btnClear.addActionListener(e -> clearForm());
        txtVerifyPhone.addActionListener(e -> handleHandover());
        btnConfirm.addActionListener(e -> handleHandover());
    }

    /**
     * Allows SearchPanel or MainDashboardFrame to jump directly to a tracking
     * number.
     */
    public void loadTracking(String trackingNo) {
        String key = trackingNo == null ? "" : trackingNo.trim().toUpperCase();
        txtTracking.setText(key);
        txtVerifyPhone.setText("");

        if (key.isEmpty()) {
            activeParcel = null;
            clearDetailsOnly();
            setVerificationEnabled(false);
            setFeedback("Please enter a tracking number.", STATUS_OVERDUE);
            return;
        }

        DemoParcel parcel = demoParcels.get(key);
        if (parcel == null) {
            activeParcel = null;
            clearDetailsOnly();
            setVerificationEnabled(false);
            setFeedback("Parcel not found: " + key, STATUS_OVERDUE);
            return;
        }

        activeParcel = parcel;
        txtRecipient.setText(parcel.recipientName);
        txtBlockUnit.setText(parcel.blockUnit);
        txtCourier.setText(parcel.courierName);
        txtShelfSlot.setText(parcel.slotId);
        txtArrivalTime.setText(parcel.arrivalTime);
        txtRegisteredPhone.setText(parcel.recipientPhone);
        txtStatus.setText(parcel.status);
        styleStatusField(parcel.status);

        boolean alreadyCollected = "COLLECTED".equalsIgnoreCase(parcel.status);
        setVerificationEnabled(!alreadyCollected);
        if (alreadyCollected) {
            setFeedback(
                    "Already collected on " + parcel.collectionTime + " by " + parcel.collectorName + ".",
                    STATUS_COLLECTED);
        } else {
            setFeedback("Enter the resident's phone number to confirm handover.", ACCENT_BLUE);
            txtVerifyPhone.requestFocusInWindow();
        }
    }

    private void handleHandover() {
        if (activeParcel == null) {
            setFeedback("Find a parcel before confirming collection.", STATUS_OVERDUE);
            return;
        }
        if ("COLLECTED".equalsIgnoreCase(activeParcel.status)) {
            setFeedback("This parcel has already been collected.", STATUS_OVERDUE);
            return;
        }

        String enteredPhone = txtVerifyPhone.getText().trim();
        if (enteredPhone.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the resident's phone number before releasing the parcel.",
                    "Phone Number Required",
                    JOptionPane.WARNING_MESSAGE);
            setFeedback("Verification failed: phone number is required.", STATUS_OVERDUE);
            return;
        }

        if (!enteredPhone.equals(activeParcel.recipientPhone)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Phone number does not match the registered recipient (" + activeParcel.recipientName + ").",
                    "Verification Failed",
                    JOptionPane.ERROR_MESSAGE);
            setFeedback("Verification failed: phone number mismatch.", STATUS_OVERDUE);
            return;
        }

        // Update mock record
        String timestamp = LocalDateTime.now().format(ISO_FORMAT);
        activeParcel.status = "COLLECTED";
        activeParcel.collectionTime = timestamp;
        activeParcel.handledBy = "ST001";
        activeParcel.collectorName = activeParcel.recipientName;
        activeParcel.collectorContact = enteredPhone;

        txtStatus.setText("COLLECTED");
        styleStatusField("COLLECTED");
        setVerificationEnabled(false);

        String message = "Parcel " + activeParcel.trackingNumber + " handed over to " + activeParcel.recipientName
                + ".\nCollection Time: " + timestamp
                + "\nHandled By: ST001 (Demo)"
                + "\nShelf slot " + activeParcel.slotId + " marked FREE.";
        JOptionPane.showMessageDialog(this, message, "Handover Complete", JOptionPane.INFORMATION_MESSAGE);
        setFeedback("Handover recorded — slot " + activeParcel.slotId + " freed.", STATUS_COLLECTED);
    }

    private void setVerificationEnabled(boolean enabled) {
        txtVerifyPhone.setEditable(enabled);
        txtVerifyPhone.setEnabled(enabled);
        txtVerifyPhone.setBackground(enabled ? Color.WHITE : READONLY_BG);
        btnConfirm.setEnabled(enabled);
    }

    private void clearForm() {
        activeParcel = null;
        txtTracking.setText("");
        txtVerifyPhone.setText("");
        clearDetailsOnly();
        setVerificationEnabled(false);
        setFeedback(" ", Color.DARK_GRAY);
    }

    private void clearDetailsOnly() {
        txtRecipient.setText("");
        txtBlockUnit.setText("");
        txtCourier.setText("");
        txtShelfSlot.setText("");
        txtArrivalTime.setText("");
        txtRegisteredPhone.setText("");
        txtStatus.setText("");
        txtStatus.setForeground(Color.BLACK);
    }

    private void styleStatusField(String status) {
        if ("OVERDUE".equalsIgnoreCase(status)) {
            txtStatus.setForeground(STATUS_OVERDUE);
        } else if ("COLLECTED".equalsIgnoreCase(status)) {
            txtStatus.setForeground(STATUS_COLLECTED);
        } else {
            txtStatus.setForeground(ACCENT_BLUE);
        }
        txtStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    private void setFeedback(String text, Color color) {
        lblFeedback.setText(text);
        lblFeedback.setForeground(color);
    }

    private void addDivider() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(sep);
        add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private static JTextField readOnlyField() {
        JTextField tf = new JTextField();
        tf.setEditable(false);
        tf.setBackground(READONLY_BG);
        return tf;
    }

    private static JPanel labeledField(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.add(boldLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private static JLabel boldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        return lbl;
    }

    private static JLabel hintLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(Color.GRAY);
        return lbl;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - CollectPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(680, 540);
            frame.setLocationRelativeTo(null);
            frame.add(new CollectPanel());
            frame.setVisible(true);
        });
    }
}