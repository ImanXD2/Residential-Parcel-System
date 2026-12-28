package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class ResidentPanel extends JPanel {

    private final List<String[]> residents = new ArrayList<>();
    private final JTextField txtQuery = new JTextField(20);
    private final JComboBox<String> cbBlockFilter = new JComboBox<>(new String[] {"ALL", "A", "B", "C"});
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel lblCount = new JLabel();

    public ResidentPanel() {
        String[] columns = {"User ID", "Name", "Phone Number", "Block", "Unit Number"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        loadDemoData();
        buildUI();
        refreshTable(residents);
    }

    private void loadDemoData() {
        // Exact rows from data/residents.csv
        residents.add(new String[] {"R001", "Fazikri Afendi", "011-2233445", "A", "01-05"});
        residents.add(new String[] {"R002", "Mohamed Fauzan", "012-3344556", "A", "02-10"});
        residents.add(new String[] {"R003", "Hairell Hanafi", "013-4455667", "B", "03-02"});
        residents.add(new String[] {"R004", "Muhammad Iman", "014-5566778", "B", "05-12"});
        residents.add(new String[] {"R005", "Mei Mei", "016-6677889", "C", "04-08"});
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // Top section
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Resident Directory");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel lblHint = new JLabel("Demo mode (data/residents.csv sample records)");
        lblHint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblHint.setForeground(Color.GRAY);
        titleRow.add(lblTitle, BorderLayout.WEST);
        titleRow.add(lblHint, BorderLayout.EAST);
        topContainer.add(titleRow);
        topContainer.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 210, 210)),
            new EmptyBorder(6, 10, 6, 10)
        ));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterLeft.add(new JLabel("Search (ID / Name / Phone / Unit):"));
        filterLeft.add(txtQuery);
        filterLeft.add(new JLabel("Block:"));
        filterLeft.add(cbBlockFilter);

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnFilter = new JButton("Filter");
        JButton btnShowAll = new JButton("Show All");
        filterRight.add(btnFilter);
        filterRight.add(btnShowAll);

        filterBar.add(filterLeft, BorderLayout.CENTER);
        filterBar.add(filterRight, BorderLayout.EAST);
        topContainer.add(filterBar);

        add(topContainer, BorderLayout.NORTH);

        // Center table
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom actions
        JPanel footer = new JPanel(new BorderLayout());
        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("+ Add Resident");
        JButton btnEdit = new JButton("Edit Selected");
        leftBtns.add(btnAdd);
        leftBtns.add(btnEdit);

        lblCount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCount.setForeground(Color.DARK_GRAY);

        footer.add(leftBtns, BorderLayout.WEST);
        footer.add(lblCount, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // Listeners
        btnFilter.addActionListener(e -> applyFilter());
        txtQuery.addActionListener(e -> applyFilter());
        cbBlockFilter.addActionListener(e -> applyFilter());

        btnShowAll.addActionListener(e -> {
            txtQuery.setText("");
            cbBlockFilter.setSelectedItem("ALL");
            refreshTable(residents);
        });

        btnAdd.addActionListener(e -> openAddDialog());
        btnEdit.addActionListener(e -> openEditDialog());
    }

    private void applyFilter() {
        String q = txtQuery.getText().trim().toLowerCase();
        String block = String.valueOf(cbBlockFilter.getSelectedItem());
        List<String[]> matches = new ArrayList<>();

        for (String[] r : residents) {
            boolean blockOk = "ALL".equals(block) || r[3].equalsIgnoreCase(block);
            boolean textOk = q.isEmpty()
                || r[0].toLowerCase().contains(q)
                || r[1].toLowerCase().contains(q)
                || r[2].toLowerCase().contains(q)
                || r[4].toLowerCase().contains(q);
            if (blockOk && textOk) {
                matches.add(r);
            }
        }
        refreshTable(matches);
    }

    private void openAddDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        AddResidentDialog dialog = new AddResidentDialog(owner, computeNextId());
        dialog.setVisible(true);

        String[] created = dialog.getResidentData();
        if (created == null) {
            return;
        }
        for (String[] existing : residents) {
            if (existing[0].equalsIgnoreCase(created[0])) {
                JOptionPane.showMessageDialog(
                    this,
                    "User ID " + created[0] + " already exists.",
                    "Duplicate Resident ID",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }
        }
        residents.add(created);
        applyFilter();
    }

    private void openEditDialog() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Select a resident row to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        String selectedId = String.valueOf(tableModel.getValueAt(viewRow, 0));
        String[] target = null;
        for (String[] r : residents) {
            if (r[0].equalsIgnoreCase(selectedId)) {
                target = r;
                break;
            }
        }
        if (target == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        AddResidentDialog dialog = new AddResidentDialog(owner, target);
        dialog.setVisible(true);

        String[] updated = dialog.getResidentData();
        if (updated != null) {
            target[1] = updated[1];
            target[2] = updated[2];
            target[3] = updated[3];
            target[4] = updated[4];
            applyFilter();
        }
    }

    private String computeNextId() {
        int max = 0;
        for (String[] r : residents) {
            if (r[0].length() > 1 && (r[0].charAt(0) == 'R' || r[0].charAt(0) == 'r')) {
                try {
                    max = Math.max(max, Integer.parseInt(r[0].substring(1)));
                } catch (NumberFormatException ignored) {
                    // Skip non-numeric IDs
                }
            }
        }
        return String.format("R%03d", max + 1);
    }

    private void refreshTable(List<String[]> rows) {
        tableModel.setRowCount(0);
        for (String[] r : rows) {
            tableModel.addRow(r);
        }
        lblCount.setText("Showing " + rows.size() + " of " + residents.size() + " resident(s)");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test - ResidentPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(760, 460);
            frame.setLocationRelativeTo(null);
            frame.add(new ResidentPanel());
            frame.setVisible(true);
        });
    }
}