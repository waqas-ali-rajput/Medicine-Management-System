import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

import model.Admin;
import model.Customer;
import service.InventoryService;
import service.BillingService;

/**
 * MainGUI - Entry point for the Pharmacy Management System (Swing GUI).
 *
 * Reuses the existing model and service classes from the console version.
 * Default admin credentials match Main3.java: username "waqas", password "78631".
 */
public class MainGUI extends JFrame {

    // Shared services (one instance for the whole app)
    private final InventoryService inventory = new InventoryService();
    private final BillingService billingService = new BillingService();
    private final Admin admin = new Admin(1, "System Admin", "waqas", "78631");

    // Resolved at startup - works no matter what folder the program is launched from
    private static final String MEDICINE_FILE = resolveDataFile("medicine.txt");
    private static final String BILL_FILE = resolveDataFile("bill.txt");

    /**
     * Find a data file regardless of working directory.
     * Tries (in order): ./data, ./Data, ../data, ../Data, then creates ./data.
     * This handles both running from the project root AND from IDE bin/ folders.
     */
    private static String resolveDataFile(String filename) {
        String[] candidates = {"data", "Data", "../data", "../Data"};
        for (String dir : candidates) {
            java.io.File f = new java.io.File(dir, filename);
            if (f.exists()) return f.getPath();
        }
        // Nothing found - create ./data and use that
        java.io.File dataDir = new java.io.File("data");
        if (!dataDir.exists()) dataDir.mkdirs();
        return new java.io.File(dataDir, filename).getPath();
    }

    // Theme colors
    static final Color PRIMARY = new Color(46, 125, 137);     // teal
    static final Color PRIMARY_DARK = new Color(34, 95, 105);
    static final Color ACCENT = new Color(231, 111, 81);      // soft orange
    static final Color BG = new Color(245, 247, 250);
    static final Color CARD = Color.WHITE;
    static final Color TEXT = new Color(40, 50, 60);
    static final Color MUTED = new Color(120, 130, 140);

    public MainGUI() {
        setTitle("Pharmacy Management System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);

        // Load existing medicines from file at startup
        try {
            inventory.loadFromFile(MEDICINE_FILE);
        } catch (Exception e) {
            // first run / missing file - that's fine
        }

        showHomeScreen();
        setVisible(true);
    }

    // ---------------- Home Screen ----------------
    private void showHomeScreen() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Pharmacy Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Inventory \u2022 Billing \u2022 Customer Service");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(220, 235, 240));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(Box.createRigidArea(new Dimension(0, 4)));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Center - two big cards: Admin / Customer
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 20, 0, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        gbc.gridx = 0;
        center.add(buildRoleCard(
                "Admin Login",
                "Manage inventory, add or remove medicines, monitor stock and expiry.",
                "Login as Admin",
                PRIMARY,
                this::showAdminLogin), gbc);

        gbc.gridx = 1;
        center.add(buildRoleCard(
                "Customer",
                "Browse medicines, add to cart, and checkout with automatic billing.",
                "Continue as Customer",
                ACCENT,
                this::showCustomerSetup), gbc);

        add(center, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("\u00A9 Pharmacy Management System", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(MUTED);
        footer.setBorder(new EmptyBorder(10, 0, 15, 0));
        add(footer, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private JPanel buildRoleCard(String title, String desc, String btnText,
                                 Color accentColor, Runnable onClick) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235), 1),
                new EmptyBorder(30, 30, 30, 30)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLbl.setForeground(accentColor);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descLbl = new JTextArea(desc);
        descLbl.setEditable(false);
        descLbl.setLineWrap(true);
        descLbl.setWrapStyleWord(true);
        descLbl.setBackground(CARD);
        descLbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descLbl.setForeground(TEXT);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        descLbl.setBorder(new EmptyBorder(12, 0, 20, 0));

        JButton btn = makeButton(btnText, accentColor);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> onClick.run());

        card.add(titleLbl);
        card.add(descLbl);
        card.add(Box.createVerticalGlue());
        card.add(btn);

        return card;
    }

    // ---------------- Admin Login ----------------
    private void showAdminLogin() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel header = makeHeader("Admin Login", "Enter your credentials to continue");
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));
        card.setPreferredSize(new Dimension(400, 280));

        JLabel userLbl = makeFieldLabel("Username");
        JTextField userFld = makeTextField();
        JLabel passLbl = makeFieldLabel("Password");
        JPasswordField passFld = new JPasswordField();
        styleField(passFld);

        JLabel hint = new JLabel("Hint: waqas / 78631");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = makeButton("Login", PRIMARY);
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backBtn = makeGhostButton("Back");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> showHomeScreen());

        ActionListener tryLogin = e -> {
            String u = userFld.getText().trim();
            String p = new String(passFld.getPassword());
            if (admin.login(u, p)) {
                openAdminPanel();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        };
        loginBtn.addActionListener(tryLogin);
        passFld.addActionListener(tryLogin);

        card.add(userLbl);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(userFld);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(passLbl);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(passFld);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(hint);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(loginBtn);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(backBtn);

        form.add(card);
        add(form, BorderLayout.CENTER);

        revalidate();
        repaint();
        userFld.requestFocusInWindow();
    }

    private void openAdminPanel() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        AdminPanel panel = new AdminPanel(inventory, MEDICINE_FILE, this::showHomeScreen);
        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // ---------------- Customer Setup ----------------
    private void showCustomerSetup() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel header = makeHeader("Customer Details", "Tell us a bit about you to get started");
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 235), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));
        card.setPreferredSize(new Dimension(420, 360));

        JTextField idFld = makeTextField();
        JTextField nameFld = makeTextField();
        JTextField phoneFld = makeTextField();

        card.add(makeFieldLabel("Customer ID"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(idFld);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        card.add(makeFieldLabel("Name"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(nameFld);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        card.add(makeFieldLabel("Phone"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(phoneFld);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton continueBtn = makeButton("Continue Shopping", ACCENT);
        continueBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        continueBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idFld.getText().trim());
                String name = nameFld.getText().trim();
                String phone = phoneFld.getText().trim();
                if (name.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please fill all fields.",
                            "Missing Info", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Customer customer = new Customer(id, name, phone);
                openCustomerPanel(customer);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Customer ID must be a number.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton backBtn = makeGhostButton("Back");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> showHomeScreen());

        card.add(continueBtn);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(backBtn);

        form.add(card);
        add(form, BorderLayout.CENTER);

        revalidate();
        repaint();
        idFld.requestFocusInWindow();
    }

    private void openCustomerPanel(Customer customer) {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        CustomerPanel panel = new CustomerPanel(
                inventory, billingService, customer,
                MEDICINE_FILE, BILL_FILE,
                this::showHomeScreen);
        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // ---------------- Shared UI helpers ----------------
    static JPanel makeHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 22));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("SansSerif", Font.PLAIN, 13));
        s.setForeground(new Color(220, 235, 240));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.add(t);
        box.add(Box.createRigidArea(new Dimension(0, 2)));
        box.add(s);
        header.add(box, BorderLayout.WEST);

        return header;
    }

    static JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    static JTextField makeTextField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    static void styleField(JTextField f) {
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    static JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);

        Color hover = bg.darker();
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    static JButton makeGhostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setForeground(MUTED);
        b.setBackground(CARD);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        return b;
    }

    // ---------------- main ----------------
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(MainGUI::new);
    }
}
