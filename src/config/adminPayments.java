package config;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import main.adminDashboard;

public class adminPayments extends JFrame {

    private final JLabel statusPill = new JLabel("LIVE");
    private final JLabel lblTodaySales = new JLabel("Today Sales: PHP 0.00");
    private final JLabel lblTodayCount = new JLabel("Transactions Today: 0");

    private final JTextField txtCardNo = new JTextField(16);
    private final JTextField txtAmount = new JTextField(16);

    private final DefaultTableModel paymentsModel = new DefaultTableModel();
    private final JTable tblPayments = new JTable(paymentsModel);

    public adminPayments() {
        buildUi();
        ensurePaymentsTable();
        ensureVipCardsTable();
        loadPaymentHistory();
        loadPaymentStats();
    }

    private void buildUi() {
        setTitle("Admin Payments");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color pageBg = new Color(235, 238, 242);
        Color headerBg = new Color(20, 20, 20);
        Color cardBg = Color.WHITE;
        Color border = new Color(210, 214, 220);
        Font labelFont = new Font("Tahoma", Font.BOLD, 11);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel title = new JLabel("ADMIN PAYMENTS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        statusPill.setOpaque(true);
        statusPill.setHorizontalAlignment(SwingConstants.CENTER);
        statusPill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusPill.setFont(new Font("Tahoma", Font.BOLD, 12));
        statusPill.setForeground(Color.WHITE);
        statusPill.setBackground(new Color(0, 150, 80));

        JButton btnBack = new JButton("BACK");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> {
            adminDashboard ad = new adminDashboard();
            ad.setVisible(true);
            dispose();
        });

        headerRight.add(statusPill);
        headerRight.add(btnBack);
        header.add(headerRight, BorderLayout.EAST);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        JPanel paymentCard = cardPanel(cardBg, border, "Payment Entry");
        addRow(paymentCard, labelFont, 0, "Card No. :", txtCardNo);
        addRow(paymentCard, labelFont, 1, "Payment Amount (PHP) :", txtAmount);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JButton btnApply = new JButton("APPLY PAYMENT");
        JButton btnClear = new JButton("CLEAR");
        JButton btnRefresh = new JButton("REFRESH");
        Font btnFont = new Font("Tahoma", Font.BOLD, 11);
        btnApply.setFont(btnFont);
        btnClear.setFont(btnFont);
        btnRefresh.setFont(btnFont);
        btnApply.setFocusPainted(false);
        btnClear.setFocusPainted(false);
        btnRefresh.setFocusPainted(false);
        btnApply.addActionListener(e -> applyPayment(false, null));
        btnClear.addActionListener(e -> clearEntry());
        btnRefresh.addActionListener(e -> {
            loadPaymentHistory();
            loadPaymentStats();
        });
        actions.add(btnApply);
        actions.add(btnClear);
        actions.add(btnRefresh);
        addRow(paymentCard, labelFont, 2, "Actions :", actions);

        JPanel vipButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        vipButtons.setOpaque(false);
        JButton btnSilverVip = new JButton("SILVER VIP CARD (PHP 150)");
        JButton btnGoldVip = new JButton("GOLD VIP CARD (PHP 200)");
        JButton btnPlatinumVip = new JButton("PLATINUM VIP CARD (PHP 250)");
        btnSilverVip.setFont(btnFont);
        btnGoldVip.setFont(btnFont);
        btnPlatinumVip.setFont(btnFont);
        btnSilverVip.setFocusPainted(false);
        btnGoldVip.setFocusPainted(false);
        btnPlatinumVip.setFocusPainted(false);
        btnSilverVip.addActionListener(e -> applyVipPayment("Silver VIP Card", 150.0));
        btnGoldVip.addActionListener(e -> applyVipPayment("Gold VIP Card", 200.0));
        btnPlatinumVip.addActionListener(e -> applyVipPayment("Platinum VIP Card", 250.0));
        vipButtons.add(btnSilverVip);
        vipButtons.add(btnGoldVip);
        vipButtons.add(btnPlatinumVip);
        addRow(paymentCard, labelFont, 3, "VIP Cards :", vipButtons);

        JPanel statsCard = cardPanel(cardBg, border, "Today Summary");
        lblTodaySales.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblTodayCount.setFont(new Font("Tahoma", Font.BOLD, 13));
        addRow(statsCard, labelFont, 0, "Sales :", lblTodaySales);
        addRow(statsCard, labelFont, 1, "Transactions :", lblTodayCount);

        JPanel tableCard = cardPanel(cardBg, border, "Recent Payments");
        paymentsModel.setColumnIdentifiers(new String[]{
            "ID", "Date/Time", "Card No.", "Customer", "Amount"
        });
        tblPayments.setRowHeight(24);
        tblPayments.setFillsViewportHeight(true);
        tblPayments.setShowVerticalLines(false);
        tblPayments.setGridColor(new Color(225, 225, 225));
        tblPayments.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JTableHeader th = tblPayments.getTableHeader();
        th.setFont(new Font("Tahoma", Font.BOLD, 12));
        th.setPreferredSize(new java.awt.Dimension(th.getPreferredSize().width, 30));

        JScrollPane sp = new JScrollPane(tblPayments);
        sp.setBorder(BorderFactory.createEmptyBorder());

        GridBagConstraints tc = new GridBagConstraints();
        tc.gridx = 0;
        tc.gridy = 2;
        tc.gridwidth = 2;
        tc.weightx = 1;
        tc.weighty = 1;
        tc.fill = GridBagConstraints.BOTH;
        tc.insets = new Insets(8, 4, 2, 4);
        tableCard.add(sp, tc);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        content.add(paymentCard, c);

        c.gridy = 1;
        content.add(statsCard, c);

        c.gridy = 2;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(tableCard, c);

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel cardPanel(Color bg, Color border, String title) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        JLabel t = new JLabel(title);
        t.setFont(new Font("Tahoma", Font.BOLD, 12));
        card.add(t, c);

        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        card.add(new JSeparator(), c);
        return card;
    }

    private void addRow(JPanel card, Font labelFont, int rowIdx, String key, java.awt.Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;

        int baseRow = 2 + rowIdx;

        c.gridx = 0;
        c.gridy = baseRow;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel k = new JLabel(key);
        k.setFont(labelFont);
        k.setForeground(new Color(40, 40, 40));
        card.add(k, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(field, c);
    }

    private void ensurePaymentsTable() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                statusPill.setText("DB OFFLINE");
                statusPill.setBackground(new Color(160, 80, 0));
                return;
            }

            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS payment_transactions (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "  customer_id INTEGER NOT NULL, " +
                "  amount REAL NOT NULL, " +
                "  method TEXT NOT NULL, " +
                "  reference_no TEXT, " +
                "  notes TEXT, " +
                "  is_applied INTEGER DEFAULT 0, " +
                "  applied_at TEXT, " +
                "  created_at TEXT DEFAULT (datetime('now', 'localtime')), " +
                "  FOREIGN KEY (customer_id) REFERENCES customers(id)" +
                ")"
            );
            // Best-effort schema updates for existing DBs
            try { conn.createStatement().execute("ALTER TABLE payment_transactions ADD COLUMN is_applied INTEGER DEFAULT 0"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE payment_transactions ADD COLUMN applied_at TEXT"); } catch (Exception ignored) { }
        } catch (Exception e) {
            statusPill.setText("ERROR");
            statusPill.setBackground(new Color(160, 0, 0));
        }
    }

    private void applyPayment(boolean isVipPurchase, String vipTier) {
        String cardNoRaw = txtCardNo.getText().trim();
        String amountRaw = txtAmount.getText().trim();

        if (cardNoRaw.isEmpty() || amountRaw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Card No. and amount are required.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountRaw);
            if (amount <= 0) throw new NumberFormatException("amount must be positive");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a valid number greater than 0.");
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            conn.setAutoCommit(false);

            CustomerLookup customer = resolveCustomer(conn, cardNoRaw);
            if (customer == null) {
                conn.rollback();
                return;
            }
            int customerId = customer.customerId;
            int cardNo = customer.cardNo;
            String customerName = customer.customerName;

            String vipCardNo = null;
            String vipPassword = null;

            if (isVipPurchase) {
                Integer membershipId = membershipIdForVipTier(vipTier);
                if (membershipId == null) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Unknown VIP tier: " + vipTier);
                    return;
                }

                // VIP purchase updates membership only.
                PreparedStatement updMembership = conn.prepareStatement(
                    "UPDATE customers SET membership_id = ? WHERE id = ?"
                );
                updMembership.setInt(1, membershipId);
                updMembership.setInt(2, customerId);
                updMembership.executeUpdate();
            } else {
                // Normal top-up: update balance immediately.
                PreparedStatement topUp = conn.prepareStatement(
                    "UPDATE customers SET balance = balance + ?, total_topup = total_topup + ? WHERE id = ?"
                );
                topUp.setDouble(1, amount);
                topUp.setDouble(2, amount);
                topUp.setInt(3, customerId);
                topUp.executeUpdate();
            }

            PreparedStatement insertPayment = conn.prepareStatement(
                "INSERT INTO payment_transactions (customer_id, amount, method, reference_no, notes, is_applied) " +
                "VALUES (?, ?, ?, ?, ?, ?)"
            );
            insertPayment.setInt(1, customerId);
            insertPayment.setDouble(2, amount);
            insertPayment.setString(3, isVipPurchase ? vipTier : "Member Payment");
            insertPayment.setString(4, null);
            insertPayment.setString(5, null);
            insertPayment.setInt(6, isVipPurchase ? 1 : 0);
            insertPayment.executeUpdate();

            if (isVipPurchase) {
                vipCardNo = generateVipCardNo(conn);
                vipPassword = generateVipPassword();
                PreparedStatement vipInsert = conn.prepareStatement(
                    "INSERT INTO vip_cards (customer_id, tier_name, card_no, card_password) VALUES (?, ?, ?, ?)"
                );
                vipInsert.setInt(1, customerId);
                vipInsert.setString(2, vipTier);
                vipInsert.setString(3, vipCardNo);
                vipInsert.setString(4, vipPassword);
                vipInsert.executeUpdate();
            }

            conn.commit();

            String msg = "Payment recorded for " + customerName + " (Card #" + cardNo + "). Amount: PHP " + String.format("%.2f", amount);
            if (!isVipPurchase) {
                msg += "\n\nYou can now go to Top-up Amount.";
            }
            JOptionPane.showMessageDialog(this, msg);
            adminDashboard ad = new adminDashboard();
            ad.setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error processing payment: " + ex.getMessage());
        }
    }

    private Integer membershipIdForVipTier(String vipTier) {
        if (vipTier == null) return null;
        if ("Silver VIP Card".equalsIgnoreCase(vipTier)) return 2;
        if ("Gold VIP Card".equalsIgnoreCase(vipTier)) return 3;
        if ("Platinum VIP Card".equalsIgnoreCase(vipTier)) return 4;
        return null;
    }

    private static class CustomerLookup {
        final int customerId;
        final int cardNo;
        final String customerName;

        CustomerLookup(int customerId, int cardNo, String customerName) {
            this.customerId = customerId;
            this.cardNo = cardNo;
            this.customerName = customerName;
        }
    }

    private CustomerLookup resolveCustomer(Connection conn, String cardOrNameInput) throws Exception {
        // First try Card No. (numeric id)
        try {
            int cardNo = Integer.parseInt(cardOrNameInput);
            PreparedStatement byId = conn.prepareStatement(
                "SELECT id, full_name FROM customers WHERE id = ?"
            );
            byId.setInt(1, cardNo);
            ResultSet rs = byId.executeQuery();
            if (rs.next()) {
                return new CustomerLookup(rs.getInt("id"), rs.getInt("id"), rs.getString("full_name"));
            }
        } catch (NumberFormatException ignored) {
            // Not numeric; continue with name lookup
        }

        // Then try exact full name match (case-insensitive)
        PreparedStatement byName = conn.prepareStatement(
            "SELECT id, full_name FROM customers WHERE lower(full_name) = lower(?)"
        );
        byName.setString(1, cardOrNameInput);
        ResultSet nameRs = byName.executeQuery();
        if (!nameRs.next()) {
            JOptionPane.showMessageDialog(this, "No customer found. Enter a valid Card No. or exact customer name.");
            return null;
        }

        int id = nameRs.getInt("id");
        String fullName = nameRs.getString("full_name");
        if (nameRs.next()) {
            JOptionPane.showMessageDialog(this, "Multiple customers have that name. Please use Card No. instead.");
            return null;
        }
        return new CustomerLookup(id, id, fullName);
    }

    private void applyVipPayment(String vipName, double amount) {
        txtAmount.setText(String.valueOf((int) amount));
        applyPayment(true, vipName);
    }

    private void ensureVipCardsTable() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS vip_cards (" +
                "  id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "  customer_id INTEGER NOT NULL, " +
                "  tier_name TEXT NOT NULL, " +
                "  card_no TEXT UNIQUE NOT NULL, " +
                "  card_password TEXT NOT NULL, " +
                "  is_used INTEGER DEFAULT 0, " +
                "  used_by_customer_id INTEGER, " +
                "  used_at TEXT, " +
                "  created_at TEXT DEFAULT (datetime('now', 'localtime')), " +
                "  FOREIGN KEY (customer_id) REFERENCES customers(id)" +
                ")"
            );

            // If table existed previously without the new columns, add them best-effort.
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN is_used INTEGER DEFAULT 0"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_by_customer_id INTEGER"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_at TEXT"); } catch (Exception ignored) { }
        } catch (Exception ignored) { }
    }

    private String generateVipCardNo(Connection conn) throws Exception {
        for (int i = 0; i < 20; i++) {
            String candidate = "VIP" + String.format("%03d", (int) (Math.random() * 1000));
            PreparedStatement check = conn.prepareStatement("SELECT 1 FROM vip_cards WHERE card_no = ?");
            check.setString(1, candidate);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) return candidate;
        }
        return "VIP" + String.format("%03d", (int) (System.currentTimeMillis() % 1000));
    }

    private String generateVipPassword() {
        return "P" + String.format("%04d", (int) (Math.random() * 10000));
    }

    private void loadPaymentHistory() {
        paymentsModel.setRowCount(0);
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;

            statusPill.setText("LIVE");
            statusPill.setBackground(new Color(0, 150, 80));

            String sql =
                "SELECT pt.id, pt.created_at, c.id AS card_no, c.full_name, " +
                "       pt.amount " +
                "FROM payment_transactions pt " +
                "JOIN customers c ON c.id = pt.customer_id " +
                "ORDER BY pt.id DESC " +
                "LIMIT 120";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                paymentsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("created_at"),
                    rs.getInt("card_no"),
                    rs.getString("full_name"),
                    String.format("PHP %.2f", rs.getDouble("amount"))
                });
            }
        } catch (Exception ex) {
            statusPill.setText("ERROR");
            statusPill.setBackground(new Color(160, 0, 0));
        }
    }

    private void loadPaymentStats() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;

            String today = LocalDate.now().toString();
            PreparedStatement pst = conn.prepareStatement(
                "SELECT COUNT(*) AS tx_count, COALESCE(SUM(amount), 0) AS sales " +
                "FROM payment_transactions " +
                "WHERE date(created_at) = ?"
            );
            pst.setString(1, today);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                lblTodaySales.setText("Today Sales: PHP " + String.format("%.2f", rs.getDouble("sales")));
                lblTodayCount.setText("Transactions Today: " + rs.getInt("tx_count"));
            }
        } catch (Exception ignored) { }
    }

    private void clearEntry() {
        txtCardNo.setText("");
        txtAmount.setText("");
        txtCardNo.requestFocus();
    }
}
