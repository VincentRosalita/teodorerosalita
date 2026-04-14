/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package main;

import config.adminSettings;
import config.adminPayments;
import config.config;
import config.monitorUsers;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Renato Masangcay
 */
public class adminDashboard extends javax.swing.JFrame {
    
    private static final double PRICE_PER_HOUR = 15.0;
    private static final int PC_COUNT = 10;
    private Timer onlineTimer;

    /**
     * Creates new form adminDashboard
     */
    public adminDashboard() {
        initComponents();
        initAdminListeners();
        loadCustomersTable();
        initOnlineIndicator();
    }

    private void initOnlineIndicator() {
        // Refresh online indicator periodically
        updateOnlineIndicator();
        if (onlineTimer != null) onlineTimer.stop();
        onlineTimer = new Timer(5000, e -> updateOnlineIndicator());
        onlineTimer.start();

        jLabel8.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                String details = buildOnlineDetails();
                javax.swing.JOptionPane.showMessageDialog(adminDashboard.this, details, "Online PCs", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel8.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private void updateOnlineIndicator() {
        int enabled = getEnabledPcCount();
        List<String> runningUsers = getRunningSessionUsers(enabled);
        int online = runningUsers.size();
        jLabel8.setText("ONLINE: " + online + "/" + enabled + " (click)");
    }

    private String buildOnlineDetails() {
        List<Integer> enabledPcs = getEnabledPcs();
        List<String> runningUsers = getRunningSessionUsers(enabledPcs.size());

        StringBuilder sb = new StringBuilder();
        sb.append("Enabled PCs: ").append(enabledPcs.size()).append("/").append(PC_COUNT).append("\n\n");
        int idx = 0;
        for (int pc : enabledPcs) {
            String who = idx < runningUsers.size() ? runningUsers.get(idx) : "-";
            sb.append("PC").append(pc).append(" : ").append(who).append("\n");
            idx++;
        }
        if (enabledPcs.isEmpty()) {
            sb.append("No PCs are enabled in Admin Settings.");
        }
        return sb.toString();
    }

    private int getEnabledPcCount() {
        return getEnabledPcs().size();
    }

    private List<Integer> getEnabledPcs() {
        List<Integer> pcs = new ArrayList<>();
        try (Connection conn = config.connectDB()) {
            if (conn == null) return pcs;
            ensureAppSettings(conn);
            for (int i = 1; i <= PC_COUNT; i++) {
                String v = getSetting(conn, "pc" + i + "_enabled", "1");
                if ("1".equals(v)) pcs.add(i);
            }
        } catch (Exception ignored) { }
        return pcs;
    }

    private List<String> getRunningSessionUsers(int limit) {
        List<String> users = new ArrayList<>();
        if (limit <= 0) return users;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return users;
            String sql =
                "SELECT u.username " +
                "FROM customer_sessions cs " +
                "JOIN users u ON u.id = cs.user_id " +
                "WHERE cs.end_ts IS NULL " +
                "ORDER BY cs.start_ts ASC " +
                "LIMIT ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, limit);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                users.add(rs.getString(1));
            }
        } catch (Exception ignored) { }
        return users;
    }

    private void ensureAppSettings(Connection conn) {
        try {
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS app_settings (" +
                "  key TEXT PRIMARY KEY, " +
                "  value TEXT" +
                ")"
            );
        } catch (Exception ignored) { }
    }

    private String getSetting(Connection conn, String key, String def) {
        try (PreparedStatement pst = conn.prepareStatement("SELECT value FROM app_settings WHERE key = ?")) {
            pst.setString(1, key);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception ignored) { }
        return def;
    }

    /**
     * Wire admin dashboard labels (e.g. VIEW USERS) to their handlers
     */
    private void initAdminListeners() {
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
        
        // MONITOR USERS
        jLabel4.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                monitorUsers mu = new monitorUsers();
                mu.setVisible(true);
                adminDashboard.this.dispose();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });

        // SETTINGS
        jLabel6.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                adminSettings as = new adminSettings();
                as.setVisible(true);
                adminDashboard.this.dispose();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel6.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });

        // PAYMENTS
        jLabel10.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                adminPayments ap = new adminPayments();
                ap.setVisible(true);
                adminDashboard.this.dispose();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel10.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel10.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });

        // LOG OUT
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                loginpage lp = new loginpage();
                lp.setVisible(true);
                adminDashboard.this.dispose();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel5.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /**
     * Loads customers and their membership information into the main table.
     * Assumes a schema:
     *   customers(id, full_name, membership_id, balance, ...)
     *   membership_levels(id, name, discount_pct, discount_amount, ...)
     */
    private void loadCustomersTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0); // Clear existing data

        String[] columnNames = {
            "ID",
            "customername",
            "membership",
            "balance",
            "status",
            "discount(%)",
            "discount(₱)"
        };
        model.setColumnIdentifiers(columnNames);

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Database connection failed!");
                return;
            }

            String sql =
                "SELECT c.id, c.full_name, ml.name AS membership_name, " +
                "       c.balance, " +
                "       (ml.discount_pct * 100.0) AS discount_percent, " +
                "       ml.discount_amount " +
                "FROM customers c " +
                "JOIN membership_levels ml ON c.membership_id = ml.id " +
                "ORDER BY c.id";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                double balance = rs.getDouble("balance");
                String status = balance > 0 ? "PAID" : "UNPAID";
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("membership_name"),
                    balance,
                    status,
                    rs.getDouble("discount_percent"),
                    rs.getDouble("discount_amount")
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Error loading customers: " + e.getMessage());
        }
    }

    /**
     * Updates the customer identified by card no. with the given membership and adds top-up to balance.
     * Card no. = customer id in the database.
     */
    private void applyMembershipAndTopUp(int membershipId, Double fixedTopUp) {
        String cardNoStr = jTextField7.getText().trim();
        if (cardNoStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter Card No.", "Card No. required", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        int cardNo;
        try {
            cardNo = Integer.parseInt(cardNoStr);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Card No. must be a number.", "Invalid Card No.", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        double topUp = 0;
        if (fixedTopUp != null) {
            topUp = fixedTopUp;
            jTextField6.setText(String.valueOf(fixedTopUp.intValue()));
        } else {
            String topUpStr = jTextField6.getText().trim();
            if (!topUpStr.isEmpty()) {
                try {
                    topUp = Double.parseDouble(topUpStr);
                    if (topUp < 0) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Top-up amount cannot be negative.", "Invalid amount", javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException e) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Top-up must be a number (e.g. 3 for ₱3).", "Invalid amount", javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }
        
        int addedMinutes = 0;
        if (topUp > 0 && PRICE_PER_HOUR > 0) {
            addedMinutes = (int) Math.round((topUp / PRICE_PER_HOUR) * 60.0);
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            String sql = "UPDATE customers " +
                    "SET membership_id = ?, " +
                    "    balance = balance + ?, " +
                    "    total_topup = total_topup + ? " +
                    "WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, membershipId);
            pst.setDouble(2, topUp);
            pst.setDouble(3, topUp);
            pst.setInt(4, cardNo);
            int updated = pst.executeUpdate();
            if (updated == 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "No customer found with Card No. " + cardNo + ". Add the customer first.", "Not found", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            loadCustomersTable();
            jTextField6.setText("");
            String msg = "Customer #" + cardNo + " updated.";
            if (topUp > 0) msg += " ₱" + topUp + " top-up applied (" + addedMinutes + " min added).";
            javax.swing.JOptionPane.showMessageDialog(this, msg, "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error updating customer: " + e.getMessage());
        }
    }

    /**
     * VIP purchase flow (Silver/Gold/Platinum):
     * - Update membership_id only
     * - Generate VIP card credentials (Card No + Password)
     * - IMPORTANT: do NOT add balance until customer redeems via Recharge Card
     */
    private void applyVipCardAndMembership(int membershipId, String vipTier) {
        String cardNoStr = jTextField7.getText().trim();
        if (cardNoStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter Card No.", "Card No. required", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int customerId;
        try {
            customerId = Integer.parseInt(cardNoStr);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Card No. must be a number.", "Invalid Card No.", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            conn.setAutoCommit(false);

            ensureVipCardsTable(conn);

            PreparedStatement updMembership = conn.prepareStatement(
                "UPDATE customers SET membership_id = ? WHERE id = ?"
            );
            updMembership.setInt(1, membershipId);
            updMembership.setInt(2, customerId);
            int updated = updMembership.executeUpdate();
            if (updated == 0) {
                conn.rollback();
                javax.swing.JOptionPane.showMessageDialog(this, "No customer found with Card No. " + customerId + ".", "Not found", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }

            String vipCardNo = generateVipCardNo(conn);
            String vipPassword = generateVipPassword();

            PreparedStatement insertVip = conn.prepareStatement(
                "INSERT INTO vip_cards (customer_id, tier_name, card_no, card_password) VALUES (?, ?, ?, ?)"
            );
            insertVip.setInt(1, customerId);
            insertVip.setString(2, vipTier);
            insertVip.setString(3, vipCardNo);
            insertVip.setString(4, vipPassword);
            insertVip.executeUpdate();

            conn.commit();

            loadCustomersTable();
            jTextField6.setText("");

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "VIP Card Created (" + vipTier + ")\nCard No.: " + vipCardNo + "\nPassword: " + vipPassword,
                "Success",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error creating VIP card: " + e.getMessage());
        }
    }

    private void ensureVipCardsTable(Connection conn) {
        try {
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
            // Best-effort for existing DBs missing columns
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN is_used INTEGER DEFAULT 0"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_by_customer_id INTEGER"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_at TEXT"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN created_at TEXT"); } catch (Exception ignored) { }
        } catch (Exception ignored) { }
    }

    private String generateVipCardNo(Connection conn) throws Exception {
        for (int i = 0; i < 50; i++) {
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.JPanel jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("ADMIN DASHBOARD");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(21, 21, 21))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1170, -1));

        jPanel3.setBackground(new java.awt.Color(102, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("VIEW USERS");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 200, 80));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("MONITOR USERS");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 150, 200, 80));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("LOG OUT");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 470, 200, 80));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("MEMBERSHIPS");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 10, 200, 80));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("SETTINGS");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 220, 200, 80));

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("PAYMENTS");
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 290, 200, 80));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 200, 570));

        jTextField6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField6ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField6, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 200, 280, 30));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("TOP-UP AMOUNT ($):");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 200, -1, 30));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 250, 600, 400));

        jButton3.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton3.setText("MEMBER");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 100, 190, 80));

        jButton4.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton4.setText("SILVER VIP");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 310, 190, 40));

        jButton5.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton5.setText("PLATINUM VIP");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 600, 190, 40));

        jButton6.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton6.setText("GOLD VIP");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 460, 190, 40));

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("ONLINE:");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 100, -1, 30));

        jTextField7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField7ActionPerformed(evt);
            }
        });
        jPanel1.add(jTextField7, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 150, 280, 30));

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("CARD NO.");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 150, -1, 30));

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/93c9f192-c857-4123-8e75-5a2259659cb1.jpg"))); // NOI18N
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 210, -1, -1));

        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/58c2d011-077f-40fd-a279-abecebffbfea.jpg"))); // NOI18N
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 360, -1, -1));

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/019279a1-39d1-4aa1-9be4-e24bcc145565.jpg"))); // NOI18N
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(810, 510, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        viewusers vu = new viewusers();
        vu.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel2MouseClicked

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        applyMemberFromPaidAmount(); // MEMBER
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        showVipCardIfPaidOrRedirect(2, "Silver VIP Card"); // SILVER VIP
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        showVipCardIfPaidOrRedirect(4, "Platinum VIP Card"); // PLATINUM VIP
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        showVipCardIfPaidOrRedirect(3, "Gold VIP Card"); // GOLD VIP
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed

    private void requirePaymentFirst() {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Please use the PAYMENTS menu before selecting membership.",
            "Payment Required",
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        );
        adminPayments ap = new adminPayments();
        ap.setVisible(true);
        this.dispose();
    }

    private void applyMemberFromPaidAmount() {
        String cardNoStr = jTextField7.getText().trim();
        String topUpStr = jTextField6.getText().trim();

        if (cardNoStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter Card No.", "Card No. required", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (topUpStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter Top-up Amount.", "Top-up required", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int customerId;
        double typedAmount;
        try {
            customerId = Integer.parseInt(cardNoStr);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Card No. must be a number.", "Invalid Card No.", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            typedAmount = Double.parseDouble(topUpStr);
            if (typedAmount <= 0) throw new NumberFormatException("amount <= 0");
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Top-up Amount must be a valid positive number.", "Invalid amount", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            conn.setAutoCommit(false);

            PreparedStatement pendingPst = conn.prepareStatement(
                "SELECT id, amount FROM payment_transactions " +
                "WHERE customer_id = ? AND method = 'Member Payment' AND COALESCE(is_applied, 0) = 0 " +
                "ORDER BY id DESC LIMIT 1"
            );
            pendingPst.setInt(1, customerId);
            ResultSet prs = pendingPst.executeQuery();
            if (!prs.next()) {
                conn.rollback();
                requirePaymentFirst();
                return;
            }

            int paymentId = prs.getInt("id");
            double paidAmount = prs.getDouble("amount");
            if (Math.abs(paidAmount - typedAmount) > 0.0001) {
                conn.rollback();
                javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Please enter the same payment amount (PHP " + String.format("%.2f", paidAmount) + ") in Top-up Amount.",
                    "Amount mismatch",
                    javax.swing.JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            PreparedStatement updCustomer = conn.prepareStatement(
                "UPDATE customers SET membership_id = 1, balance = balance + ?, total_topup = total_topup + ? WHERE id = ?"
            );
            updCustomer.setDouble(1, paidAmount);
            updCustomer.setDouble(2, paidAmount);
            updCustomer.setInt(3, customerId);
            int updated = updCustomer.executeUpdate();
            if (updated == 0) {
                conn.rollback();
                javax.swing.JOptionPane.showMessageDialog(this, "No customer found with Card No. " + customerId + ".", "Not found", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }

            PreparedStatement markApplied = conn.prepareStatement(
                "UPDATE payment_transactions SET is_applied = 1, applied_at = datetime('now', 'localtime') WHERE id = ?"
            );
            markApplied.setInt(1, paymentId);
            markApplied.executeUpdate();

            conn.commit();

            loadCustomersTable();
            jTextField6.setText("");
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Member top-up applied. PHP " + String.format("%.2f", paidAmount) + " added to balance.",
                "Success",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error applying member top-up: " + e.getMessage());
        }
    }

    private void showVipCardIfPaidOrRedirect(int membershipId, String vipTier) {
        String cardNoStr = jTextField7.getText().trim();
        if (cardNoStr.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter Card No.", "Card No. required", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int customerId;
        try {
            customerId = Integer.parseInt(cardNoStr);
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Card No. must be a number.", "Invalid Card No.", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            // Find latest unused VIP card for this customer + selected tier (means payment was done)
            PreparedStatement vipPst = conn.prepareStatement(
                "SELECT card_no, card_password FROM vip_cards " +
                "WHERE customer_id = ? AND tier_name = ? AND COALESCE(is_used, 0) = 0 " +
                "ORDER BY id DESC LIMIT 1"
            );
            vipPst.setInt(1, customerId);
            vipPst.setString(2, vipTier);
            ResultSet vrs = vipPst.executeQuery();

            if (!vrs.next()) {
                requirePaymentFirst();
                return;
            }

            String vipCardNo = vrs.getString("card_no");
            String vipPassword = vrs.getString("card_password");

            // Keep membership in sync after a successful paid tier selection.
            PreparedStatement updMembership = conn.prepareStatement(
                "UPDATE customers SET membership_id = ? WHERE id = ?"
            );
            updMembership.setInt(1, membershipId);
            updMembership.setInt(2, customerId);
            updMembership.executeUpdate();

            loadCustomersTable();

            javax.swing.JOptionPane.showMessageDialog(
                this,
                "VIP Card Created (" + vipTier + ")\nCard No.: " + vipCardNo + "\nPassword: " + vipPassword,
                "VIP Card",
                javax.swing.JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(adminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(adminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(adminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(adminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new adminDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    // End of variables declaration//GEN-END:variables
}
