import javax.swing.*;
import javax.swing.border.EmptyBorder;
// import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Bill;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Medicine;
import service.BillingService;
import service.InventoryService;

/**
 * CustomerPanel - browse medicines, manage cart, and checkout.
 * Uses Cart, BillingService, and InventoryService directly.
 */
public class CustomerPanel extends JPanel {

    private final InventoryService inventory;
    private final BillingService billingService;
    private final Customer customer;
    private final Cart cart = new Cart();
    private final String medicineFile;
    private final String billFile;
    private final Runnable onExit;

    private DefaultTableModel medicineModel;
    private DefaultTableModel cartModel;
    private JTable medicineTable;
    private JTable cartTable;
    private JLabel cartTotalLbl;
    private JLabel cartCountLbl;

    public CustomerPanel(InventoryService inventory, BillingService billingService,
                         Customer customer, String medicineFile, String billFile,
                         Runnable onExit) {
        this.inventory = inventory;
        this.billingService = billingService;
        this.customer = customer;
        this.medicineFile = medicineFile;
        this.billFile = billFile;
        this.onExit = onExit;

        setLayout(new BorderLayout());
        setBackground(MainGUI.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);

        refreshMedicines();
        refreshCart();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainGUI.ACCENT);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel t = new JLabel("Welcome, " + customer.getName());
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel("Customer ID: " + customer.getId() + "  \u2022  " + customer.getPhone());
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setForeground(new Color(255, 235, 225));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.add(t);
        box.add(Box.createRigidArea(new Dimension(0, 2)));
        box.add(s);
        header.add(box, BorderLayout.WEST);

        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        exitBtn.setForeground(MainGUI.ACCENT);
        exitBtn.setBackground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.setBorderPainted(false);
        exitBtn.setBorder(new EmptyBorder(8, 18, 8, 18));
        exitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitBtn.addActionListener(e -> {
            if (!cart.getItems().isEmpty()) {
                int c = JOptionPane.showConfirmDialog(this,
                        "Your cart has items. Exit anyway?",
                        "Confirm Exit", JOptionPane.YES_NO_OPTION);
                if (c != JOptionPane.YES_OPTION) return;
            }
            onExit.run();
        });
        header.add(exitBtn, BorderLayout.EAST);

        return header;
    }

    private JSplitPane buildBody() {
        JPanel left = buildMedicinesPanel();
        JPanel right = buildCartPanel();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.6);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setBackground(MainGUI.BG);
        return split;
    }

    private JPanel buildMedicinesPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(MainGUI.BG);
        p.setBorder(new EmptyBorder(20, 30, 20, 15));

        JLabel title = new JLabel("Available Medicines");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(MainGUI.TEXT);
        p.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Price", "Stock", "Manufacturer"};
        medicineModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        medicineTable = new JTable(medicineModel);
        styleTable(medicineTable);

        JScrollPane scroll = new JScrollPane(medicineTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 235), 1));
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER);

        // Add to cart bar
        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addBar.setOpaque(false);

        JLabel qtyLbl = new JLabel("Quantity:");
        qtyLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        SpinnerNumberModel spinModel = new SpinnerNumberModel(1, 1, 9999, 1);
        JSpinner qtySpin = new JSpinner(spinModel);
        qtySpin.setPreferredSize(new Dimension(80, 36));

        JButton addBtn = MainGUI.makeButton("Add to Cart", MainGUI.ACCENT);
        addBtn.addActionListener(e -> addSelectedToCart((Integer) qtySpin.getValue()));

        addBar.add(qtyLbl);
        addBar.add(qtySpin);
        addBar.add(addBtn);
        p.add(addBar, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildCartPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(MainGUI.BG);
        p.setBorder(new EmptyBorder(20, 15, 20, 30));

        // Cart header with count
        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);

        JLabel title = new JLabel("Your Cart");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(MainGUI.TEXT);
        cartHeader.add(title, BorderLayout.WEST);

        cartCountLbl = new JLabel("0 items");
        cartCountLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cartCountLbl.setForeground(MainGUI.MUTED);
        cartHeader.add(cartCountLbl, BorderLayout.EAST);

        p.add(cartHeader, BorderLayout.NORTH);

        String[] cols = {"Medicine", "Qty", "Price", "Total"};
        cartModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 235), 1));
        scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER);

        // Bottom: total + actions
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));

        cartTotalLbl = new JLabel("Subtotal: Rs. 0.00");
        cartTotalLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        cartTotalLbl.setForeground(MainGUI.TEXT);
        cartTotalLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JButton removeBtn = MainGUI.makeButton("Remove Item", new Color(192, 57, 43));
        removeBtn.addActionListener(e -> removeSelectedCartItem());

        JButton clearBtn = MainGUI.makeGhostButton("Clear Cart");
        clearBtn.addActionListener(e -> {
            if (cart.getItems().isEmpty()) return;
            int c = JOptionPane.showConfirmDialog(this,
                    "Clear all items from cart?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                cart.clearCart();
                refreshCart();
            }
        });

        JButton checkoutBtn = MainGUI.makeButton("Checkout", MainGUI.PRIMARY);
        checkoutBtn.addActionListener(e -> doCheckout());

        btnRow.add(clearBtn);
        btnRow.add(removeBtn);
        btnRow.add(checkoutBtn);

        bottom.add(cartTotalLbl);
        bottom.add(Box.createRigidArea(new Dimension(0, 8)));
        bottom.add(btnRow);

        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("SansSerif", Font.PLAIN, 13));
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(255, 235, 225));
        t.setSelectionForeground(MainGUI.TEXT);

        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(240, 244, 248));
        t.getTableHeader().setForeground(MainGUI.TEXT);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 215, 220)));
        t.getTableHeader().setReorderingAllowed(false);
    }

    // ---------------- Data ----------------
    private void refreshMedicines() {
        medicineModel.setRowCount(0);
        for (Medicine m : inventory.getMedicines()) {
            // skip expired and out-of-stock for customers
            if (m.isExpired() || m.getStock() <= 0) continue;
            medicineModel.addRow(new Object[]{
                    m.getId(),
                    m.getName(),
                    String.format("Rs. %.2f", m.getPrice()),
                    m.getStock(),
                    m.getManufacturer()
            });
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem item : cart.getItems()) {
            cartModel.addRow(new Object[]{
                    item.getMedicine().getName(),
                    item.getQuantity(),
                    String.format("Rs. %.2f", item.getMedicine().getPrice()),
                    String.format("Rs. %.2f", item.getTotalPrice())
            });
            total += item.getTotalPrice();
        }
        cartTotalLbl.setText(String.format("Subtotal: Rs. %.2f", total));
        cartCountLbl.setText(cart.getItems().size() + " item"
                + (cart.getItems().size() == 1 ? "" : "s"));
    }

    // ---------------- Actions ----------------
    private void addSelectedToCart(int qty) {
        int row = medicineTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a medicine from the list.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) medicineModel.getValueAt(row, 0);
        Medicine med = inventory.searchById(id);
        if (med == null) {
            JOptionPane.showMessageDialog(this, "Medicine not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (qty > med.getStock()) {
            JOptionPane.showMessageDialog(this,
                    "Only " + med.getStock() + " in stock.",
                    "Not Enough Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        cart.addItem(med, qty);
        refreshCart();
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a cart item to remove.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        // Map cart row to medicine ID via name lookup in cart
        String name = (String) cartModel.getValueAt(row, 0);
        for (CartItem item : cart.getItems()) {
            if (item.getMedicine().getName().equals(name)) {
                cart.removeItem(item.getMedicine().getId());
                break;
            }
        }
        refreshCart();
    }

    private void doCheckout() {
        if (cart.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Your cart is empty.",
                    "Empty Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Bill bill = billingService.generateBillObject(cart);

        // Show bill dialog
        showBillDialog(bill);

        // Persist
        billingService.saveBillToFile(billFile, bill);
        customer.addBill(bill);
        cart.checkout();        // reduces stock on the Medicine objects
        cart.clearCart();
        inventory.saveToFile(medicineFile);

        refreshMedicines();
        refreshCart();
    }

    private void showBillDialog(Bill bill) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Bill Receipt", true);
        dlg.setSize(480, 600);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Pharmacy Bill");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(MainGUI.PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);

        JLabel meta = new JLabel("Bill #" + bill.getBillId() + "  \u2022  " + bill.getDateTime());
        meta.setFont(new Font("SansSerif", Font.PLAIN, 11));
        meta.setForeground(MainGUI.MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(meta);
        content.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel custLbl = new JLabel("Customer: " + customer.getName()
                + "  (" + customer.getPhone() + ")");
        custLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        custLbl.setForeground(MainGUI.TEXT);
        custLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(custLbl);
        content.add(Box.createRigidArea(new Dimension(0, 14)));

        // Items table
        String[] cols = {"Item", "Qty", "Price", "Total"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (CartItem it : bill.getItems()) {
            m.addRow(new Object[]{
                    it.getMedicine().getName(),
                    it.getQuantity(),
                    String.format("Rs. %.2f", it.getMedicine().getPrice()),
                    String.format("Rs. %.2f", it.getTotalPrice())
            });
        }
        JTable t = new JTable(m);
        styleTable(t);
        JScrollPane sc = new JScrollPane(t);
        sc.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 235), 1));
        sc.setPreferredSize(new Dimension(400, 180));
        sc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        sc.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(sc);
        content.add(Box.createRigidArea(new Dimension(0, 16)));

        // Totals
        addTotalRow(content, "Subtotal", String.format("Rs. %.2f", bill.getSubtotal()), false);
        addTotalRow(content, "Discount", String.format("- Rs. %.2f", bill.getDiscount()), false);
        addTotalRow(content, "GST (5%)", String.format("Rs. %.2f", bill.getGst()), false);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(sep);
        content.add(Box.createRigidArea(new Dimension(0, 8)));

        addTotalRow(content, "TOTAL", String.format("Rs. %.2f", bill.getFinalAmount()), true);

        content.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel thanks = new JLabel("Thank you for your purchase!");
        thanks.setFont(new Font("SansSerif", Font.ITALIC, 12));
        thanks.setForeground(MainGUI.MUTED);
        thanks.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(thanks);
        content.add(Box.createRigidArea(new Dimension(0, 16)));

        JButton ok = MainGUI.makeButton("Close", MainGUI.PRIMARY);
        ok.setAlignmentX(Component.LEFT_ALIGNMENT);
        ok.addActionListener(e -> dlg.dispose());
        content.add(ok);

        dlg.setContentPane(new JScrollPane(content));
        dlg.setVisible(true);
    }

    private void addTotalRow(JPanel parent, String label, String value, boolean bold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        Font font = new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, bold ? 16 : 13);
        Color color = bold ? MainGUI.PRIMARY : MainGUI.TEXT;

        JLabel l = new JLabel(label);
        l.setFont(font);
        l.setForeground(color);

        JLabel v = new JLabel(value);
        v.setFont(font);
        v.setForeground(color);
        v.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        parent.add(row);
    }
}
