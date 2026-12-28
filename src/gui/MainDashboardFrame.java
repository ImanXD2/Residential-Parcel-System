package gui;

import model.Staff;
import service.ParcelManager;
import util.FileHandler;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class MainDashboardFrame extends JFrame {

    // -------------------------------------------------------------------------
    // Backend & Session Fields (passed in from LoginFrame / Role 2)
    // -------------------------------------------------------------------------

    private ParcelManager manager;          // Shared business-logic object
    private Staff currentStaff;             // Staff member who logged in
    private FileHandler fileHandler;        // CSV persistence helper (Role 2)

    // -------------------------------------------------------------------------
    // Top Area Components: Menu Bar, Banner, Toolbar
    // -------------------------------------------------------------------------

    private JMenuBar menuBar = new JMenuBar();                      // File, Parcels, Residents, Help
    private JPanel topPanel = new JPanel();                         // Holds banner + toolbar
    private JPanel bannerPanel = new JPanel(new BorderLayout());    // Title + logged-in staff name
    private JToolBar toolBar = new JToolBar();                      // Quick panel switch buttons

    // -------------------------------------------------------------------------
    // Center Card Panel (one card per screen)
    // -------------------------------------------------------------------------

    private JPanel cardPanel = new JPanel();                        // CardLayout container
    private CardLayout cardLayout = new CardLayout();               // Switches between panels

    // Card names, also used by switchPanel() and the menu/toolbar buttons
    public static final String CARD_CHECK_IN = "Check In";
    public static final String CARD_COLLECT = "Collect";
    public static final String CARD_SEARCH = "Search";
    public static final String CARD_RESIDENTS = "Residents";

    // -------------------------------------------------------------------------
    // Constructor & UI Builder
    // -------------------------------------------------------------------------

    public MainDashboardFrame(ParcelManager manager, Staff currentStaff) {
        super("Residential Parcel Tracking - Dashboard");

        // Keep the backend references for the panels and save/logout actions
        this.manager = manager;
        this.currentStaff = currentStaff;
        this.fileHandler = new FileHandler("data"); // default CSV folder (Role 2)

        buildMenuBar();     // Top menu: File, Parcels, Residents, Help
        buildBanner();      // App title + logged-in staff name
        buildToolBar();     // Quick switch buttons
        buildTopPanel();    // Stack banner + toolbar
        buildCardPanel();   // CheckInPanel + placeholders for Collect/Search/Residents

        setJMenuBar(menuBar);                       // Attach menu bar at the top
        add(topPanel, BorderLayout.NORTH);          // Top area: banner + toolbar
        add(cardPanel, BorderLayout.CENTER);        // Center: active screen

        setSize(900, 720);
        setMinimumSize(new Dimension(760, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);                // Center on screen
    }

    // -------------------------------------------------------------------------
    // Menu Bar: File, Parcels, Residents, Help
    // -------------------------------------------------------------------------

    private void buildMenuBar() {

        // -------- File menu --------
        JMenu fileMenu = new JMenu("File");
            JMenuItem miSave = new JMenuItem("Save Data");      // Calls saveData()
            JMenuItem miLogout = new JMenuItem("Log Out");      // Returns to LoginFrame
            JMenuItem miExit = new JMenuItem("Exit");           // Closes application

            miSave.addActionListener(e -> saveData());          // Save CSV data through FileHandler
            miLogout.addActionListener(e -> handleLogout());    // Back to the login screen
            miExit.addActionListener(e -> System.exit(0));      // Exit app

            fileMenu.add(miSave);
            fileMenu.add(miLogout);
            fileMenu.addSeparator();
            fileMenu.add(miExit);

        // -------- Parcels menu --------
        JMenu parcelsMenu = new JMenu("Parcels");
            JMenuItem miCheckIn = new JMenuItem("Check In Parcel");
            JMenuItem miCollect = new JMenuItem("Collect Parcel");
            JMenuItem miSearch = new JMenuItem("Search Parcels");

            miCheckIn.addActionListener(e -> switchPanel(CARD_CHECK_IN));   // Show CheckInPanel
            miCollect.addActionListener(e -> switchPanel(CARD_COLLECT));    // Show placeholder / CollectPanel
            miSearch.addActionListener(e -> switchPanel(CARD_SEARCH));      // Show placeholder / SearchPanel

            parcelsMenu.add(miCheckIn);
            parcelsMenu.add(miCollect);
            parcelsMenu.add(miSearch);

        // -------- Residents menu --------
        JMenu residentsMenu = new JMenu("Residents");
            JMenuItem miManageResidents = new JMenuItem("Manage Residents");

            miManageResidents.addActionListener(e -> switchPanel(CARD_RESIDENTS)); // Show placeholder / ResidentPanel
            residentsMenu.add(miManageResidents);

        // -------- Help menu --------
        JMenu helpMenu = new JMenu("Help");
            JMenuItem miAbout = new JMenuItem("About");

            miAbout.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Residential Parcel Tracking System\n"
                    + "DITP3113 Object Oriented Programming - Group Project\n"
                    + "Java Swing prototype",
                "About",
                JOptionPane.INFORMATION_MESSAGE
            ));
            helpMenu.add(miAbout);

        // Add all menus to the bar
        menuBar.add(fileMenu);
        menuBar.add(parcelsMenu);
        menuBar.add(residentsMenu);
        menuBar.add(helpMenu);
    }

    // -------------------------------------------------------------------------
    // Banner: App title + logged-in staff name
    // -------------------------------------------------------------------------

    private void buildBanner() {
        bannerPanel.setBorder(new EmptyBorder(12, 16, 12, 16)); // Padding around banner

        // -------- Left side: logo + app title --------
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftPanel.setOpaque(false);

        File logoFile = new File("assets/icons/logo.png");
        if (!logoFile.exists()) {
            logoFile = new File("../assets/icons/logo.png");
        }
        if (logoFile.exists()) {
            ImageIcon rawIcon = new ImageIcon(logoFile.getPath());
            Image scaled = rawIcon.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            leftPanel.add(new JLabel(new ImageIcon(scaled)));
        }

        JLabel lblTitle = new JLabel("Residential Parcel Tracking System");
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel lblSubtitle = new JLabel("Parcel Room Staff Dashboard");
            lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lblSubtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel();
            titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
            lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);       // Align title left
            lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);    // Align subtitle left
            titlePanel.add(lblTitle);
            titlePanel.add(lblSubtitle);

        leftPanel.add(titlePanel);

        // -------- Right side: logged-in staff name --------
        String staffName = (currentStaff != null) ? currentStaff.getName() : "Unknown";
        JLabel lblLoggedIn = new JLabel("Logged in as: " + staffName);
            lblLoggedIn.setFont(new Font("SansSerif", Font.BOLD, 12));

        bannerPanel.add(leftPanel, BorderLayout.WEST);      // Logo + title on the left
        bannerPanel.add(lblLoggedIn, BorderLayout.EAST);    // Staff name on the right
    }

    // -------------------------------------------------------------------------
    // Toolbar: Quick switch buttons for every main panel
    // -------------------------------------------------------------------------

    private void buildToolBar() {
        toolBar.setFloatable(false); // Keep toolbar fixed in place

        JButton btnCheckIn = new JButton("Check In");
        JButton btnCollect = new JButton("Collect");
        JButton btnSearch = new JButton("Search");
        JButton btnResidents = new JButton("Residents");
        JButton btnSave = new JButton("Save Data");

        // Each button just switches the CardLayout card
        btnCheckIn.addActionListener(e -> switchPanel(CARD_CHECK_IN));
        btnCollect.addActionListener(e -> switchPanel(CARD_COLLECT));
        btnSearch.addActionListener(e -> switchPanel(CARD_SEARCH));
        btnResidents.addActionListener(e -> switchPanel(CARD_RESIDENTS));
        btnSave.addActionListener(e -> saveData());

        toolBar.add(btnCheckIn);
        toolBar.add(btnCollect);
        toolBar.add(btnSearch);
        toolBar.add(btnResidents);
        toolBar.addSeparator();
        toolBar.add(btnSave);
    }

    // -------------------------------------------------------------------------
    // Top Area: Banner + Toolbar stacked vertically
    // -------------------------------------------------------------------------

    private void buildTopPanel() {
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(bannerPanel);  // Title + staff name
        topPanel.add(toolBar);      // Quick switch buttons
    }

    // -------------------------------------------------------------------------
    // Center Card Panel: CheckInPanel + placeholders for the other panels
    // -------------------------------------------------------------------------

    private void buildCardPanel() {
        cardPanel.setLayout(cardLayout);

        // -------- Card 1: real Check-In panel (Role 3) --------
        CheckInPanel checkInPanel = new CheckInPanel(manager, currentStaff);
        cardPanel.add(checkInPanel, CARD_CHECK_IN);

        // -------- Cards 2-4: Collect, Search & Resident panels (Role 4) --------
        CollectPanel collectPanel = new CollectPanel();
        SearchPanel searchPanel = new SearchPanel(trackingNo -> {
            collectPanel.loadTracking(trackingNo);
            switchPanel(CARD_COLLECT);
        });
        ResidentPanel residentPanel = new ResidentPanel();

        cardPanel.add(collectPanel, CARD_COLLECT);
        cardPanel.add(searchPanel, CARD_SEARCH);
        cardPanel.add(residentPanel, CARD_RESIDENTS);
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    // Switch the center CardLayout to the card with the given name
    public void switchPanel(String name) {
        cardLayout.show(cardPanel, name); // Unknown names are silently ignored by CardLayout
    }

    // Save all data through FileHandler (Role 2)
    public void saveData() {
        try {
            fileHandler.saveAll(manager);
            JOptionPane.showMessageDialog(
                this,
                "Data saved successfully.",
                "Save Data",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Failed to save data: " + ex.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Close this dashboard and go back to the login screen
    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Log out and return to the login screen?",
            "Log Out",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();                                 // Close dashboard window
            new LoginFrame(manager).createAndShowGUI(); // Open fresh login screen
        }
    }

    // -------------------------------------------------------------------------
    // Standalone Test Runner (opened with a seeded manager while waiting for
    // the real Role 1 / Role 2 classes)
    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // Run Swing UI setup on the Event Dispatch Thread
            ParcelManager manager = new ParcelManager();
            Staff staff = manager.authenticateStaff("ST001", "pass123");

            MainDashboardFrame dashboard = new MainDashboardFrame(manager, staff);
            dashboard.setVisible(true);
        });
    }
}
