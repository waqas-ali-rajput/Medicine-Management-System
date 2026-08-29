import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
// import java.awt.event.MouseAdapter;
// import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import model.Medicine;
import service.InventoryService;

/**
 * AdminPanel - inventory CRUD operations.
 * Uses InventoryService directly (no rewrites).
 */
public class AdminPanel extends JPanel {

    private final InventoryService inventory;
    private final String medicineFile;
    private final Runnable onLogout;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusLbl;

    // Filter state
    private boolean showLowStockOnly = false;
    private boolean showExpiredOnly = false;
    private String searchTerm = "";

    public AdminPanel(InventoryService inventory, String medicineFile, Runnable onLogout) {
        this.inventory = inventory;
        this.medicineFile = medicineFile;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());
        setBackground(MainGUI.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainGUI.PRIMARY);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel t = new JLabel("Admin Dashboard");
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel("Manage your pharmacy inventory");
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setForeground(new Color(220, 235, 240));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.add(t);
        box.add(Box.createRigidArea(new Dimension(0, 2)));
        box.add(s);
        header.add(box, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.setForeground(MainGUI.PRIMARY);
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> onLogout.run());
        header.add(logoutBtn, BorderLayout.EAST);

        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(MainGUI.BG);
        body.setBorder(new EmptyBorder(20, 30, 10, 30));

        // Toolbar
        body.add(buildToolbar(), BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Name", "Price", "Stock", "Expiry Date", "Manufacturer", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 235), 1));
        scroll.getViewport().setBackground(Color.WHITE);
        body.add(scroll, BorderLayout.CENTER);

        return body;
    }

    private JPanel buildToolbar() {
        // Two stacked rows so buttons never collide on smaller windows
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBackground(MainGUI.BG);

        // -------- Row 1: search --------
        JTextField searchFld = new JTextField();
        searchFld.setPreferredSize(new Dimension(260, 36));
        searchFld.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        searchFld.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchFld.putClientProperty("JTextField.placeholderText", "Search by name...");

        JButton searchBtn = MainGUI.makeButton("Search", MainGUI.PRIMARY);
        searchBtn.addActionListener(e -> {
            searchTerm = searchFld.getText().trim().toLowerCase();
            refreshTable();
        });

        JButton clearBtn = MainGUI.makeGhostButton("Clear");
        clearBtn.addActionListener(e -> {
            searchFld.setText("");
            searchTerm = "";
            showLowStockOnly = false;
            showExpiredOnly = false;
            refreshTable();
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row1.setOpaque(false);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        row1.add(new JLabel("Search:"));
        row1.add(searchFld);
        row1.add(searchBtn);
        row1.add(clearBtn);

        // -------- Row 2: action buttons --------
        JButton addBtn = MainGUI.makeButton("+ Add Medicine", MainGUI.PRIMARY);
        addBtn.addActionListener(e -> showAddDialog());

        JButton removeBtn = MainGUI.makeButton("Remove", new Color(192, 57, 43));
        removeBtn.addActionListener(e -> removeSelected());

        JButton lowStockBtn = MainGUI.makeButton("Low Stock", new Color(243, 156, 18));
        lowStockBtn.addActionListener(e -> {
            showLowStockOnly = !showLowStockOnly;
            showExpiredOnly = false;
            refreshTable();
        });

        JButton expiredBtn = MainGUI.makeButton("Expired", new Color(155, 89, 182));
        expiredBtn.addActionListener(e -> {
            showExpiredOnly = !showExpiredOnly;
            showLowStockOnly = false;
            refreshTable();
        });

        // Force each button to honor its preferred size (prevents text squeeze/overlap)
        for (JButton b : new JButton[]{addBtn, removeBtn, lowStockBtn, expiredBtn}) {
            Dimension d = b.getPreferredSize();
            d.width = Math.max(d.width, 120);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
        }

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.add(lowStockBtn);
        row2.add(expiredBtn);
        row2.add(removeBtn);
        row2.add(addBtn);

        bar.add(row1);
        bar.add(Box.createRigidArea(new Dimension(0, 8)));
        bar.add(row2);

        return bar;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(MainGUI.BG);
        footer.setBorder(new EmptyBorder(0, 30, 15, 30));

        statusLbl = new JLabel(" ");
        statusLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLbl.setForeground(MainGUI.MUTED);
        footer.add(statusLbl, BorderLayout.WEST);

        return footer;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(220, 235, 240));
        t.setSelectionForeground(MainGUI.TEXT);

        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(240, 244, 248));
        t.getTableHeader().setForeground(MainGUI.TEXT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 215, 220)));
        t.getTableHeader().setReorderingAllowed(false);

        // Status column color renderer
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSel, focus, row, col);
                String s = String.valueOf(val);
                if (!isSel) {
                    if ("Expired".equals(s)) {
                        c.setForeground(new Color(192, 57, 43));
                    } else if ("Low Stock".equals(s)) {
                        c.setForeground(new Color(211, 124, 0));
                    } else {
                        c.setForeground(new Color(39, 132, 69));
                    }
                }
                setFont(new Font("SansSerif", Font.BOLD, 12));
                return c;
            }
        };
        t.getColumnModel().getColumn(6).setCellRenderer(statusRenderer);
    }

    // ---------------- Data ----------------
    private void refreshTable() {
        tableModel.setRowCount(0);
        int totalShown = 0;
        for (Medicine m : inventory.getMedicines()) {

            // filters
            if (!searchTerm.isEmpty() &&
                    !m.getName().toLowerCase().contains(searchTerm)) continue;
            if (showLowStockOnly && m.getStock() >= 5) continue;
            if (showExpiredOnly && !m.isExpired()) continue;

            String status;
            if (m.isExpired()) status = "Expired";
            else if (m.getStock() < 5) status = "Low Stock";
            else status = "OK";

            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    String.format("Rs. %.2f", m.getPrice()),
                    m.getStock(),
                    m.getExpiryDate(),
                    m.getManufacturer(),
                    status
            });
            totalShown++;
        }

        StringBuilder status = new StringBuilder("Showing " + totalShown + " of "
                + inventory.getMedicines().size() + " medicines");
        if (showLowStockOnly) status.append(" \u2022 Filter: Low Stock");
        if (showExpiredOnly)  status.append(" \u2022 Filter: Expired");
        if (!searchTerm.isEmpty()) status.append(" \u2022 Search: \"").append(searchTerm).append("\"");
        statusLbl.setText(status.toString());
    }

    // ---------------- Add Medicine Dialog ----------------
    private void showAddDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Add Medicine", true);
        dlg.setSize(420, 540);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Add New Medicine");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(MainGUI.PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createRigidArea(new Dimension(0, 16)));

        JTextField idFld = MainGUI.makeTextField();
        JTextField nameFld = MainGUI.makeTextField();
        JTextField priceFld = MainGUI.makeTextField();
        JTextField stockFld = MainGUI.makeTextField();
        JTextField expiryFld = MainGUI.makeTextField();
        JTextField mfgFld = MainGUI.makeTextField();

        addField(content, "Medicine ID", idFld);
        addField(content, "Name", nameFld);
        addField(content, "Price (Rs.)", priceFld);
        addField(content, "Stock Quantity", stockFld);
        addField(content, "Expiry Date (YYYY-MM-DD)", expiryFld);
        addField(content, "Manufacturer", mfgFld);

        content.add(Box.createRigidArea(new Dimension(0, 0)));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton cancel = MainGUI.makeGhostButton("Cancel");
        cancel.addActionListener(e -> dlg.dispose());

        JButton save = MainGUI.makeButton("Save", MainGUI.PRIMARY);
        save.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idFld.getText().trim());
                String name = nameFld.getText().trim();
                double price = Double.parseDouble(priceFld.getText().trim());
                int stock = Integer.parseInt(stockFld.getText().trim());
                LocalDate expiry = LocalDate.parse(expiryFld.getText().trim());
                String mfg = mfgFld.getText().trim();

                if (name.isEmpty() || mfg.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Name and manufacturer are required.",
                            "Missing Info", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (inventory.searchById(id) != null) {
                    JOptionPane.showMessageDialog(dlg,
                            "A medicine with ID " + id + " already exists.",
                            "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Medicine m = new Medicine(id, name, price, stock, expiry, mfg);
                inventory.addMedicine(m);
                inventory.saveToFile(medicineFile);
                refreshTable();
                dlg.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "ID, price, and stock must be valid numbers.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Expiry date must be in YYYY-MM-DD format.",
                        "Invalid Date", JOptionPane.WARNING_MESSAGE);
            }
        });

        btns.add(cancel);
        btns.add(save);
        content.add(btns);

        dlg.setContentPane(content);
        dlg.setVisible(true);
    }

    private void addField(JPanel parent, String label, JTextField field) {
        JLabel l = MainGUI.makeFieldLabel(label);
        parent.add(l);
        parent.add(Box.createRigidArea(new Dimension(0, 4)));
        parent.add(field);
        parent.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    // ---------------- Remove ----------------
    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a medicine to remove.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove \"" + name + "\" (ID: " + id + ") from inventory?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            inventory.removeMedicine(id);
            inventory.saveToFile(medicineFile);
            refreshTable();
        }
    }
}
