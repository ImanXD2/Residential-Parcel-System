package gui;

import exception.DuplicateTrackingException;
import exception.InvalidInputException;
import model.Parcel;
import model.Resident;
import model.ShelfSlot;
import model.Staff;
import service.ParcelManager;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CheckInPanel extends JPanel {

    // -------------------------------------------------------------------------
    // Backend Fields (passed in from MainDashboardFrame)
    // -------------------------------------------------------------------------

    private ParcelManager manager;          // Shared business-logic object (Role 2)
    private Staff currentStaff;             // Staff member who logged in

    // -------------------------------------------------------------------------
    // Batch Timestamp State & Formatting
    // -------------------------------------------------------------------------

    private String savedBatchTime = "None"; // Holds saved timestamp for batch scanning
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // Date & time format

    // -------------------------------------------------------------------------
    // Constructor & UI Builder
    // -------------------------------------------------------------------------

    public CheckInPanel(ParcelManager manager, Staff currentStaff) {
        this.manager = manager;             // Store backend reference
        this.currentStaff = currentStaff;   // Store logged-in staff

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); // Stack rows vertically
        setBorder(new EmptyBorder(15, 20, 15, 20)); // Outer padding

        // ---------------------------------------------------------------------
        // Section 1: Parcel & Recipient Details
        // ---------------------------------------------------------------------

        JTextField txtTracking = addStandardRow(
            this,
            "Tracking Number",
            "*Last 6 digits of ID, e.g. XX849241"
        );

        // Courier Brand (Dropdown + editable "Other" text field beside it)

        JPanel courierPanel = new JPanel(new BorderLayout(0, 3)); // Make row for courier
            courierPanel.setBorder(new EmptyBorder(0, 0, 12, 0)); // Padding equivalent
            courierPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55)); // Size limit

            // -------- Make row for text ---------
            JPanel courierHeader = new JPanel(new BorderLayout()); // Make row for text
                JLabel lblCourierTitle = new JLabel("Courier Brand");  // Add Title
                lblCourierTitle.setFont(new Font("SansSerif", Font.BOLD, 12));  // Text Customization

                JLabel lblCourierHint = new JLabel("*Select courier or choose Other");  // Text
                lblCourierHint.setFont(new Font("SansSerif", Font.PLAIN, 11));  // Font
                lblCourierHint.setForeground(Color.GRAY);   // Colour

                courierHeader.add(lblCourierTitle, BorderLayout.WEST); // Add text on the west side
                courierHeader.add(lblCourierHint, BorderLayout.EAST);  // Add text on the east side

            // Make row for input
        JPanel courierInputRow = new JPanel(new BorderLayout(8, 0));
            String[] couriers = {"J&T", "Shopee Express", "DHL", "Pos Laju", "Ninja Van", "Other"};
            JComboBox<String> cbCourier = new JComboBox<>(couriers);    // Dropdown menu

            JTextField txtOtherCourier = new JTextField();  // Textfield incase no appropriate couriers
                txtOtherCourier.setEditable(false); // Uneditable first, edtitable later
                txtOtherCourier.setEnabled(false);
                txtOtherCourier.setBackground(new Color(235, 235, 235));

                    cbCourier.addActionListener(e -> { // Checks dropdown menu for Other selected
                        boolean isOther = "Other".equals(cbCourier.getSelectedItem()); // Becomes true if selected
                        txtOtherCourier.setEditable(isOther); // All true
                        txtOtherCourier.setEnabled(isOther);

                        if (isOther) {
                            txtOtherCourier.setBackground(Color.WHITE);
                            txtOtherCourier.requestFocusInWindow();
                        } else {
                            txtOtherCourier.setText(""); // Clears text if it had been typed
                            txtOtherCourier.setBackground(new Color(235, 235, 235)); // Change bg colour to make it appear uneditable
                        }
                    });

            courierInputRow.add(cbCourier, BorderLayout.WEST); // Add input
            courierInputRow.add(txtOtherCourier, BorderLayout.CENTER);

        courierPanel.add(courierHeader, BorderLayout.NORTH);    // Positions stuff
        courierPanel.add(courierInputRow, BorderLayout.CENTER);
        add(courierPanel);

        // ----- Textfield input for recipient name
        JTextField txtRecipient = addStandardRow(
            this,
            "Recipient",
            "*Resident ID or full name"
        );

        // ---------------------------------------------------------------------
        // Section 2: Arrival Time (Sync, Save, Load + Saved Batch Indicator)
        // ---------------------------------------------------------------------

        JPanel arrivalPanel = new JPanel(new BorderLayout(5, 5)); // Make row for arrival time
            arrivalPanel.setBorder(new EmptyBorder(0, 0, 12, 0)); // Bottom spacing
            arrivalPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85)); // Size limit

            JLabel lblArrivalTitle = new JLabel("Arrival Time"); // Add title
            lblArrivalTitle.setFont(new Font("SansSerif", Font.BOLD, 12)); // Text customization

            JTextField txtArrivalTime = new JTextField(LocalDateTime.now().format(TIME_FORMAT)); // Read-only current/batch timestamp
                txtArrivalTime.setEditable(false); // Lock editing
                txtArrivalTime.setBackground(new Color(235, 235, 235)); // Gray out background

            // -------- Buttons for syncing, saving, and loading batch time ---------
            JPanel arrivalBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0)); // Row of buttons on the right
                JButton btnSyncArrival = new JButton("Sync Now"); // Sync current time button
                JButton btnSaveArrival = new JButton("Save"); // Save time for batch button
                JButton btnLoadArrival = new JButton("Load"); // Load saved batch time button

                arrivalBtnPanel.add(btnSyncArrival); // Add sync button
                arrivalBtnPanel.add(btnSaveArrival); // Add save button
                arrivalBtnPanel.add(btnLoadArrival); // Add load button

            JLabel lblSavedIndicator = new JLabel("Saved batch time: None"); // Shows what batch time is saved
                lblSavedIndicator.setFont(new Font("SansSerif", Font.ITALIC, 11)); // Font
                lblSavedIndicator.setForeground(Color.DARK_GRAY); // Colour
                lblSavedIndicator.setHorizontalAlignment(SwingConstants.RIGHT); // Align right

                    btnSyncArrival.addActionListener(e -> { // Updates field with current time
                        txtArrivalTime.setText(LocalDateTime.now().format(TIME_FORMAT));
                    });

                    btnSaveArrival.addActionListener(e -> { // Saves current arrival field into batch memory
                        savedBatchTime = txtArrivalTime.getText();
                        lblSavedIndicator.setText("Saved batch time: " + savedBatchTime); // Update indicator text
                    });

                    btnLoadArrival.addActionListener(e -> { // Loads saved batch time into arrival field
                        if (!savedBatchTime.equals("None")) { // Check if a batch time was saved
                            txtArrivalTime.setText(savedBatchTime);
                        } else {
                            JOptionPane.showMessageDialog(this, "No arrival time saved yet!"); // Popup warning if empty
                        }
                    });

        arrivalPanel.add(lblArrivalTitle, BorderLayout.NORTH); // Put title at top
        arrivalPanel.add(txtArrivalTime, BorderLayout.CENTER); // Put time field in center
        arrivalPanel.add(arrivalBtnPanel, BorderLayout.EAST); // Put buttons on right
        arrivalPanel.add(lblSavedIndicator, BorderLayout.SOUTH); // Put saved time label at bottom
        add(arrivalPanel);

        // ---------------------------------------------------------------------
        // Section 3: Collection Time
        // ---------------------------------------------------------------------

        JPanel collectionPanel = new JPanel(new BorderLayout(5, 5)); // Make row for collection time
            collectionPanel.setBorder(new EmptyBorder(0, 0, 12, 0)); // Bottom spacing
            collectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); // Size limit

            JLabel lblCollectionTitle = new JLabel("Collection Time"); // Add title
            lblCollectionTitle.setFont(new Font("SansSerif", Font.BOLD, 12)); // Text customization

            JTextField txtCollectionTime = new JTextField("Not Collected"); // Default state before collection
                txtCollectionTime.setEditable(false); // Lock editing
                txtCollectionTime.setBackground(new Color(235, 235, 235)); // Gray out background

            JButton btnSyncCollection = new JButton("Sync Now"); // Sync current time button
                btnSyncCollection.addActionListener(e -> { // Sets collection time to now when clicked
                    txtCollectionTime.setText(LocalDateTime.now().format(TIME_FORMAT));
                });

        collectionPanel.add(lblCollectionTitle, BorderLayout.NORTH); // Put title at top
        collectionPanel.add(txtCollectionTime, BorderLayout.CENTER); // Put time field in center
        collectionPanel.add(btnSyncCollection, BorderLayout.EAST); // Put sync button on right
        add(collectionPanel);

        // ---------------------------------------------------------------------
        // Section 4: Divider Line
        // ---------------------------------------------------------------------

        JSeparator separator = new JSeparator(); // Horizontal break line
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10)); // Stretch width, cap height
        add(separator); // Add divider
        add(Box.createRigidArea(new Dimension(0, 10))); // Vertical spacing below divider

        // ---------------------------------------------------------------------
        // Section 5: Storage Assignment (Manual vs Auto)
        // ---------------------------------------------------------------------

        JPanel storageHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); // Row for mode radio buttons
            storageHeaderPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); // Size limit

            JLabel lblStorage = new JLabel("Storage Assignment:   "); // Section label
            lblStorage.setFont(new Font("SansSerif", Font.BOLD, 12)); // Text customization

            JRadioButton rbManual = new JRadioButton("Manual", true); // Manual option (selected by default)
            JRadioButton rbAuto = new JRadioButton("Auto"); // Auto option
            ButtonGroup bgStorage = new ButtonGroup(); // Group so only one radio button can be active
                bgStorage.add(rbManual);
                bgStorage.add(rbAuto);

            storageHeaderPanel.add(lblStorage); // Add label
            storageHeaderPanel.add(rbManual); // Add Manual radio
            storageHeaderPanel.add(rbAuto); // Add Auto radio
        add(storageHeaderPanel);

        // -------- Build the slot dropdown from the real ShelfSlot list in ParcelManager ---------
        // (This replaces the old hardcoded placeholder arrays.)
        List<ShelfSlot> allSlots = manager.getSlots(); // All shelf slots loaded by Role 2
        String[] slotIds = new String[allSlots.size()];
        for (int i = 0; i < allSlots.size(); i++) {
            slotIds[i] = allSlots.get(i).getSlotId(); // e.g. S-A1, S-A2
        }

        // -------- Manual storage dropdown ---------
        JPanel manualPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); // Slot dropdown row
            manualPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35)); // Size limit
            JLabel lblSlot = new JLabel("Slot:"); // Small label before dropdown
            JComboBox<String> cbSlot = new JComboBox<>(slotIds); // Slot dropdown from real data
            manualPanel.add(lblSlot);
            manualPanel.add(cbSlot);

        // -------- Auto storage display ---------
        JPanel autoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Left-aligned auto slot label
            autoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35)); // Size limit
            JLabel lblAutoAssigned = new JLabel(); // Filled by updateAutoLabel() below
                lblAutoAssigned.setFont(new Font("SansSerif", Font.BOLD, 13)); // Font
                lblAutoAssigned.setForeground(new Color(0, 102, 204)); // Blue highlight colour
            autoPanel.add(lblAutoAssigned);
            autoPanel.setVisible(false); // Hidden initially since Manual is default

        // Helper: find the first unoccupied slot and show it in the auto label
        Runnable updateAutoLabel = () -> {
            ShelfSlot nextFree = null;
            for (ShelfSlot slot : manager.getSlots()) {
                if (!slot.isOccupied()) {
                    nextFree = slot; // First free slot in the list
                    break;
                }
            }
            if (nextFree == null) {
                lblAutoAssigned.setText("Auto-Assigned Slot: No free slot available");
            } else {
                lblAutoAssigned.setText("Auto-Assigned Slot: " + nextFree.getSlotId()
                    + " (" + nextFree.getLocation() + ")");
            }
        };

                rbManual.addActionListener(e -> { // Show Manual dropdown, hide Auto label
                    manualPanel.setVisible(true);
                    autoPanel.setVisible(false);
                });

                rbAuto.addActionListener(e -> { // Show Auto label, hide Manual dropdown
                    manualPanel.setVisible(false);
                    autoPanel.setVisible(true);
                    updateAutoLabel.run(); // Refresh next available slot
                });

        add(manualPanel); // Add manual panel
        add(autoPanel); // Add auto panel

        // ---------------------------------------------------------------------
        // Section 6: Submit Action
        // ---------------------------------------------------------------------

        add(Box.createRigidArea(new Dimension(0, 20))); // Space above submit button
        JButton btnSubmit = new JButton("Check In Parcel"); // Submit button
        btnSubmit.setAlignmentX(Component.CENTER_ALIGNMENT); // Center inside vertical BoxLayout
        add(btnSubmit);

            btnSubmit.addActionListener(e -> { // Collect values and check in the parcel
                // -------- Read the form values --------
                String tracking = txtTracking.getText().trim();
                String selectedCourier = "Other".equals(cbCourier.getSelectedItem()) // Use custom text if Other is chosen
                    ? txtOtherCourier.getText().trim()
                    : (String) cbCourier.getSelectedItem();
                String recipientInput = txtRecipient.getText().trim();
                String arrivalText = txtArrivalTime.getText().trim();

                // -------- Basic empty-field check --------
                if (tracking.isEmpty() || selectedCourier.isEmpty() || recipientInput.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Please fill in Tracking Number, Courier Brand and Recipient.",
                        "Missing Input",
                        JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                try {
                    // -------- Convert the arrival text into LocalDateTime --------
                    LocalDateTime arrivalTime = LocalDateTime.parse(arrivalText, TIME_FORMAT);

                    // -------- Match typed recipient against registered residents --------
                    Resident recipient = null;
                    for (Resident resident : manager.getResidents()) {
                        if (resident.getId().equalsIgnoreCase(recipientInput)
                                || resident.getName().equalsIgnoreCase(recipientInput)) {
                            recipient = resident; // Match by ID or full name
                            break;
                        }
                    }
                    if (recipient == null) {
                        JOptionPane.showMessageDialog(
                            this,
                            "No registered resident found for: " + recipientInput
                                + "\nType the resident's ID or full name.",
                            "Resident Not Found",
                            JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // -------- Build the Parcel object --------
                    Parcel parcel = new Parcel(tracking, selectedCourier, recipient, arrivalTime);

                    // -------- Manual slot: attach the chosen ShelfSlot --------
                    if (rbManual.isSelected()) {
                        String chosenSlotId = (String) cbSlot.getSelectedItem();
                        for (ShelfSlot slot : manager.getSlots()) {
                            if (slot.getSlotId().equals(chosenSlotId)) {
                                parcel.setSlot(slot); // ParcelManager.registerParcel() will occupy it
                                break;
                            }
                        }
                    }

                    // -------- Register through ParcelManager (validates duplicates/inputs) --------
                    manager.registerParcel(parcel, currentStaff);

                    // -------- Confirmation popup --------
                    String slotText = (parcel.getSlot() != null)
                        ? parcel.getSlot().getSlotId() + " (" + parcel.getSlot().getLocation() + ")"
                        : "Not assigned";
                    JOptionPane.showMessageDialog(
                        this,
                        "Parcel " + tracking + " checked in successfully."
                            + "\nRecipient: " + recipient.getName()
                            + "\nSlot: " + slotText,
                        "Check-In Successful",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // -------- Reset the form for the next parcel --------
                    txtTracking.setText("");
                    txtRecipient.setText("");
                    txtCollectionTime.setText("Not Collected");
                } catch (DuplicateTrackingException ex) {
                    JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Duplicate Tracking Number",
                        JOptionPane.ERROR_MESSAGE
                    );
                } catch (InvalidInputException ex) {
                    JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Check-in failed: " + ex.getMessage(),
                        "Check-In Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            });
    }

    // -------------------------------------------------------------------------
    // Layout Helpers & Standalone Test Runner
    // -------------------------------------------------------------------------

    private static JTextField addStandardRow(JPanel parent, String title, String hintText) {
        JPanel rowContainer = new JPanel(new BorderLayout(0, 3)); // Outer row wrapper
            rowContainer.setBorder(new EmptyBorder(0, 0, 12, 0)); // Bottom spacing
            rowContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55)); // Size limit

            JPanel topLabelRow = new JPanel(new BorderLayout()); // Header row for title + hint
                JLabel lblTitle = new JLabel(title); // Field title
                lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12)); // Font

                JLabel lblHint = new JLabel(hintText); // Gray helper text
                lblHint.setFont(new Font("SansSerif", Font.PLAIN, 11)); // Font
                lblHint.setForeground(Color.GRAY); // Colour

                topLabelRow.add(lblTitle, BorderLayout.WEST); // Title on left
                topLabelRow.add(lblHint, BorderLayout.EAST); // Hint on right

            JTextField textField = new JTextField(); // Input box

        rowContainer.add(topLabelRow, BorderLayout.NORTH); // Header on top
        rowContainer.add(textField, BorderLayout.CENTER); // Input below header

        parent.add(rowContainer); // Attach row to parent panel
        return textField; // Return field so caller can read input later
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // Run Swing UI setup on the Event Dispatch Thread
            JFrame testFrame = new JFrame("Test - CheckInPanel"); // Temporary test window
            testFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exit app when window closes
            testFrame.setSize(520, 620); // Window dimensions

            ParcelManager manager = new ParcelManager(); // Seeded manager while waiting for Role 2
            Staff staff = manager.authenticateStaff("ST001", "pass123"); // Test logged-in staff

            CheckInPanel panel = new CheckInPanel(manager, staff); // Real panel with backend references

            testFrame.add(panel); // Add panel to test window
            testFrame.setVisible(true); // Show window
        });
    }
}