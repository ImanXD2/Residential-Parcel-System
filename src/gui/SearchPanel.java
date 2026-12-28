package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class SearchPanel extends JPanel {

    private static final Color ACCENT_BLUE = new Color(0, 102, 204);
    private static final Color STATUS_OVERDUE = new Color(185, 28, 28);
    private static final Color STATUS_COLLECTED = new Color(22, 101, 52);

    private final List<String[]> demoRows = new ArrayList<>();
    private final Consumer<String> onOpenInCollect;

    private final JRadioButton rbTracking = new JRadioButton("By Tracking No.", true);
    private final JRadioButton rbUnit = new JRadioButton("By Block & Unit");
    private final JRadioButton rbStatus = new JRadioButton("By Status");

    private final CardLayout filterCardLayout = new CardLayout();
    private final JPanel filterCardPanel = new JPanel(filterCardLayout);

    private final JTextField txtTracking = new JTextField(18);
    private final JComboBox<String> cbBlock = new JComboBox<>(new String[] { "ALL", "A", "B", "C" });
    private final JTextField txtUnit = new JTextField(10);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] { "ALL", "STORED", "OVERDUE", "COLLECTED" });

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblCount = new JLabel();

    public SearchPanel() {
        this(null);
    }

    public SearchPanel(Consumer<String> onOpenInCollect) {
        this.onOpenInCollect = onOpenInCollect;

        String[] columns = {
                "Tracking No", "Courier", "Recipient", "Block", "Unit",
                "Shelf Slot", "Arrival Time", "Collection Time", "Status", "Handled By"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        loadDemoData();
        buildUI();
        populateTable(demoRows);
    }

    private void loadDemoData() {
        // Exact rows from data/parcels.csv joined with data/residents.csv
        demoRows.add(new String[] {
                "TRK1001", "J&T Express", "Fazikri", "A", "01-05",
                "S-A1", "2026-12-06T14:30:00", "-", "STORED", "ST001"
        });
        demoRows.add(new String[] {
                "TRK1002", "PosLaju", "Fauzan", "A", "02-10",
                "S-A2", "2026-11-25T10:15:00", "-", "OVERDUE", "ST001"
        });
        demoRows.add(new String[] {
                "TRK1003", "Shopee Express", "Hairell", "B", "03-02",
                "S-B1", "2026-12-01T09:00:00", "2026-12-02T17:20:00", "COLLECTED", "ST002"
        });
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Top section: Title + search modes + dynamic filter bar
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Search & Lookup Parcels");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblHint = new JLabel("Demo mode (data/parcels.csv sample records)");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblHint.setForeground(Color.GRAY);
        titleRow.add(lblTitle, BorderLayout.WEST);
        titleRow.add(lblHint, BorderLayout.EAST);
        topContainer.add(titleRow);
        topContainer.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ButtonGroup bgMode = new ButtonGroup();
        bgMode.add(rbTracking);
        bgMode.add(rbUnit);
        bgMode.add(rbStatus);
        JLabel lblMode = new JLabel("Search Mode:");
        lblMode.setFont(new Font("SansSerif", Font.BOLD, 12));
        modeRow.add(lblMode);
        modeRow.add(rbTracking);
        modeRow.add(rbUnit);
        modeRow.add(rbStatus);
        topContainer.add(modeRow);
        topContainer.add(Box.createRigidArea(new Dimension(0, 6)));

        // Filter Card 1: Tracking No.
        JPanel cardTracking = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cardTracking.add(new JLabel("Tracking Number:"));
        cardTracking.add(txtTracking);

        // Filter Card 2: Block & Unit
        JPanel cardUnit = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cardUnit.add(new JLabel("Block:"));
        cardUnit.add(cbBlock);
        cardUnit.add(new JLabel("Unit (optional):"));
        cardUnit.add(txtUnit);

        // Filter Card 3: Status
        JPanel cardStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cardStatus.add(new JLabel("Parcel Status:"));
        cardStatus.add(cbStatus);

        filterCardPanel.add(cardTracking, "TRACKING");
        filterCardPanel.add(cardUnit, "UNIT");
        filterCardPanel.add(cardStatus, "STATUS");

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                new EmptyBorder(4, 8, 4, 8)));
        filterBar.add(filterCardPanel, BorderLayout.CENTER);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton btnSearch = new JButton("Search");
        JButton btnOverdue = new JButton("Show Overdue");
        JButton btnReset = new JButton("Show All");
        actionBtns.add(btnSearch);
        actionBtns.add(btnOverdue);
        actionBtns.add(btnReset);
        filterBar.add(actionBtns, BorderLayout.EAST);

        topContainer.add(filterBar);
        add(topContainer, BorderLayout.NORTH);

        // Center: Results JTable
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Color-code Status column (index 8)
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(new Font("SansSerif", Font.BOLD, 11));
                if (!isSelected) {
                    String status = value == null ? "" : value.toString();
                    if ("OVERDUE".equalsIgnoreCase(status)) {
                        c.setForeground(STATUS_OVERDUE);
                    } else if ("COLLECTED".equalsIgnoreCase(status)) {
                        c.setForeground(STATUS_COLLECTED);
                    } else {
                        c.setForeground(ACCENT_BLUE);
                    }
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: Summary count + handoff shortcut button
        JPanel footer = new JPanel(new BorderLayout());
        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(Color.DARK_GRAY);

        JButton btnGoCollect = new JButton("Open Selected in Collect ->");
        footer.add(lblCount, BorderLayout.WEST);
        footer.add(btnGoCollect, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // Listeners
        rbTracking.addActionListener(e -> filterCardLayout.show(filterCardPanel, "TRACKING"));
        rbUnit.addActionListener(e -> filterCardLayout.show(filterCardPanel, "UNIT"));
        rbStatus.addActionListener(e -> filterCardLayout.show(filterCardPanel, "STATUS"));

        btnSearch.addActionListener(e -> runSearch());
        txtTracking.addActionListener(e -> runSearch());
        txtUnit.addActionListener(e -> runSearch());

        btnOverdue.addActionListener(e -> {
            rbStatus.setSelected(true);
            filterCardLayout.show(filterCardPanel, "STATUS");
            cbStatus.setSelectedItem("OVERDUE");
            runSearch();
        });

        btnReset.addActionListener(e -> {
            txtTracking.setText("");
            cbBlock.setSelectedItem("ALL");
            txtUnit.setText("");
            cbStatus.setSelectedItem("ALL");
            populateTable(demoRows);
        });

        btnGoCollect.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Select a parcel row first.",
                        "No Selection",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            String trackingNo = String.valueOf(tableModel.getValueAt(row, 0));
            if (onOpenInCollect != null) {
                onOpenInCollect.accept(trackingNo);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Selected parcel: " + trackingNo
                                + "\nWire SearchPanel(callback) in MainDashboardFrame to switch to CollectPanel.",
                        "Handover Shortcut",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    private void runSearch() {
        List<String[]> matches = new ArrayList<>();

        if (rbTracking.isSelected()) {
            String query = txtTracking.getText().trim().toUpperCase();
            for (String[] row : demoRows) {
                if (query.isEmpty() || row[0].toUpperCase().equals(query)) {
                    matches.add(row);
                }
            }
        } else if (rbUnit.isSelected()) {
            String block = String.valueOf(cbBlock.getSelectedItem());
            String unit = txtUnit.getText().trim();
            for (String[] row : demoRows) {
                boolean blockOk = "ALL".equals(block) || row[3].equalsIgnoreCase(block);
                boolean unitOk = unit.isEmpty() || row[4].equalsIgnoreCase(unit);
                if (blockOk && unitOk) {
                    matches.add(row);
                }
            }
        } else {
            String status = String.valueOf(cbStatus.getSelectedItem());
            for (String[] row : demoRows) {
                if ("ALL".equals(status) || row[8].equalsIgnoreCase(status)) {
                    matches.add(row);
                }
            }
        }

        populateTable(matches);
    }

    private void populateTable(List<String[]> rows) {
        tableModel.setRowCount(0);
        int stored = 0;
        int overdue = 0;
        int collected = 0;

        for (String[] row : rows) {
            tableModel.addRow(row);
            if ("STORED".equalsIgnoreCase(row[8])) {
                stored++;
            } else if ("OVERDUE".equalsIgnoreCase(row[8])) {
                overdue++;
            } else if ("COLLECTED".equalsIgnoreCase(row[8])) {
                collected++;
            }
        }

        lblCount.setText(String.format(
                "Showing %d parcel(s)  —  %d Stored  |  %d Overdue  |  %d Collected",
                rows.size(), stored, overdue, collected));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - SearchPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(920, 480);
            frame.setLocationRelativeTo(null);
            frame.add(new SearchPanel());
            frame.setVisible(true);
        });
    }
}