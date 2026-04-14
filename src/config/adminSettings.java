package config;

import config.config;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import main.adminDashboard;

public class adminSettings extends JFrame {

    private final JLabel statusPill = new JLabel("LIVE");

    private final JTextField txtCafeName = new JTextField(20);
    private final JComboBox<String> cmbCurrency = new JComboBox<>(new String[] { "PHP (₱)", "USD ($)" });
    private final JComboBox<String> cmbTimeFormat = new JComboBox<>(new String[] { "24-hour", "12-hour" });

    private final JTextField txtNormalRate = new JTextField(10);      // per hour
    private final JTextField txtSilverPct = new JTextField(6);        // percent
    private final JTextField txtGoldPct = new JTextField(6);
    private final JTextField txtPlatinumPct = new JTextField(6);

    private final JTextField txtAutoLogoutMin = new JTextField(10);
    private final JTextField txtMinTopUp = new JTextField(10);
    private final JTextField txtBonusPct = new JTextField(6);

    private static final int PC_COUNT = 10;
    private final JCheckBox[] chkPcEnabled = new JCheckBox[PC_COUNT];
    private final JCheckBox chkActivityLogs = new JCheckBox("Enable Activity Logs");

    private final JPasswordField txtAdminOld = new JPasswordField(18);
    private final JPasswordField txtAdminNew = new JPasswordField(18);
    private final JPasswordField txtAdminConfirm = new JPasswordField(18);

    public adminSettings() {
        for (int i = 0; i < PC_COUNT; i++) {
            chkPcEnabled[i] = new JCheckBox("Enabled");
            chkPcEnabled[i].setOpaque(false);
        }
        buildUi();
        ensureSettingsTable();
        loadSettings();
    }

    private void buildUi() {
        setTitle("Admin Settings");
        setSize(940, 620);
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

        // Header (cool like Monitor Users)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel title = new JLabel("ADMIN SETTINGS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JButton btnBack = new JButton("BACK");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> {
            // Auto-save on back then return to memberships/admin dashboard screen
            saveSettings(false);
            adminDashboard ad = new adminDashboard();
            ad.setVisible(true);
            dispose();
        });

        statusPill.setOpaque(true);
        statusPill.setHorizontalAlignment(SwingConstants.CENTER);
        statusPill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusPill.setFont(new Font("Tahoma", Font.BOLD, 12));
        statusPill.setForeground(Color.WHITE);
        statusPill.setBackground(new Color(0, 150, 80));

        headerRight.add(statusPill);
        headerRight.add(btnBack);
        header.add(headerRight, BorderLayout.EAST);

        // Scrollable main content so it fits on small screens
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        JPanel cardGeneral = cardPanel(cardBg, border, "General Settings");
        addRow(cardGeneral, labelFont, 0, "Café Name :", txtCafeName);
        addRow(cardGeneral, labelFont, 1, "Currency :", cmbCurrency);
        addRow(cardGeneral, labelFont, 2, "Time Format :", cmbTimeFormat);

        JPanel cardPricing = cardPanel(cardBg, border, "Membership & Pricing");
        addRow(cardPricing, labelFont, 0, "Normal Rate (₱/hr) :", txtNormalRate);
        addRow(cardPricing, labelFont, 1, "Silver Discount (%) :", txtSilverPct);
        addRow(cardPricing, labelFont, 2, "Gold Discount (%) :", txtGoldPct);
        addRow(cardPricing, labelFont, 3, "Platinum Discount (%) :", txtPlatinumPct);

        JPanel cardUserMgmt = cardPanel(cardBg, border, "User Management");
        JButton btnAddStaff = new JButton("ADD STAFF +");
        btnAddStaff.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnAddStaff.setFocusPainted(false);
        btnAddStaff.addActionListener(e -> addStaffFlow());
        addRow(cardUserMgmt, labelFont, 0, "Add Staff :", btnAddStaff);
        addRow(cardUserMgmt, labelFont, 1, "Role :", new JLabel("Admin"));

        JPanel cardComputer = cardPanel(cardBg, border, "Computer Settings");
        // 10 PCs, compact grid (fits + still readable)
        JPanel pcRow = new JPanel(new GridLayout(2, 5, 12, 6));
        pcRow.setOpaque(false);
        for (int i = 0; i < PC_COUNT; i++) {
            pcRow.add(wrapLine("PC " + (i + 1) + " :", chkPcEnabled[i], labelFont));
        }
        addRow(cardComputer, labelFont, 0, "PC Control :", pcRow);
        addRow(cardComputer, labelFont, 1, "Auto Logout (minutes) :", txtAutoLogoutMin);

        JPanel cardBilling = cardPanel(cardBg, border, "Billing & Top-Up");
        addRow(cardBilling, labelFont, 0, "Minimum Top-up (₱) :", txtMinTopUp);
        addRow(cardBilling, labelFont, 1, "Bonus (%) :", txtBonusPct);

        JPanel cardSecurity = cardPanel(cardBg, border, "Security");
        chkActivityLogs.setOpaque(false);
        addRow(cardSecurity, labelFont, 0, "Activity Logs :", chkActivityLogs);
        addRow(cardSecurity, labelFont, 1, "Old password :", txtAdminOld);
        addRow(cardSecurity, labelFont, 2, "New password :", txtAdminNew);
        addRow(cardSecurity, labelFont, 3, "Confirm :", txtAdminConfirm);

        JPanel pwBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pwBtns.setOpaque(false);
        JButton btnUpdatePw = new JButton("UPDATE PASSWORD");
        btnUpdatePw.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnUpdatePw.setFocusPainted(false);
        btnUpdatePw.addActionListener(e -> changeAdminPassword());
        pwBtns.add(btnUpdatePw);
        GridBagConstraints pc = new GridBagConstraints();
        pc.gridx = 1;
        pc.gridy = 2 + 4; // header rows (2) + 4 fields
        pc.weightx = 1;
        pc.fill = GridBagConstraints.HORIZONTAL;
        pc.insets = new Insets(6, 4, 0, 4);
        cardSecurity.add(pwBtns, pc);

        GridBagConstraints mc = new GridBagConstraints();
        mc.gridx = 0;
        mc.weightx = 1;
        mc.fill = GridBagConstraints.HORIZONTAL;
        mc.insets = new Insets(0, 0, 10, 0);
        mc.gridy = 0; content.add(cardGeneral, mc);
        mc.gridy++; content.add(cardPricing, mc);
        mc.gridy++; content.add(cardUserMgmt, mc);
        mc.gridy++; content.add(cardComputer, mc);
        mc.gridy++; content.add(cardBilling, mc);
        mc.gridy++; content.add(cardSecurity, mc);
        mc.gridy++; mc.weighty = 1; mc.fill = GridBagConstraints.BOTH; content.add(new JPanel(), mc);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel wrapLine(String key, java.awt.Component field, Font labelFont) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        JLabel k = new JLabel(key);
        k.setFont(labelFont);
        p.add(k);
        p.add(field);
        return p;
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

    private void ensureSettingsTable() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                statusPill.setText("DB OFFLINE");
                statusPill.setBackground(new Color(160, 80, 0));
                return;
            }
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS app_settings (" +
                "  key TEXT PRIMARY KEY, " +
                "  value TEXT" +
                ")"
            );
        } catch (Exception e) {
            statusPill.setText("ERROR");
            statusPill.setBackground(new Color(160, 0, 0));
        }
    }

    private String getSetting(Connection conn, String key, String def) {
        try (PreparedStatement pst = conn.prepareStatement("SELECT value FROM app_settings WHERE key = ?")) {
            pst.setString(1, key);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception ignored) { }
        return def;
    }

    private void putSetting(Connection conn, String key, String value) throws Exception {
        PreparedStatement pst = conn.prepareStatement(
            "INSERT INTO app_settings (key, value) VALUES (?, ?) " +
            "ON CONFLICT(key) DO UPDATE SET value = excluded.value"
        );
        pst.setString(1, key);
        pst.setString(2, value);
        pst.executeUpdate();
    }

    private void loadSettings() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            statusPill.setText("LIVE");
            statusPill.setBackground(new Color(0, 150, 80));

            txtCafeName.setText(getSetting(conn, "cafe_name", "Internet Cafe"));
            String currency = getSetting(conn, "currency", "PHP");
            cmbCurrency.setSelectedIndex("USD".equalsIgnoreCase(currency) ? 1 : 0);
            String tf = getSetting(conn, "time_format", "24");
            cmbTimeFormat.setSelectedIndex("12".equals(tf) ? 1 : 0);

            txtNormalRate.setText(getSetting(conn, "normal_rate_per_hour", "15"));
            txtSilverPct.setText(getSetting(conn, "silver_discount_pct", "5"));
            txtGoldPct.setText(getSetting(conn, "gold_discount_pct", "10"));
            txtPlatinumPct.setText(getSetting(conn, "platinum_discount_pct", "15"));

            txtAutoLogoutMin.setText(getSetting(conn, "auto_logout_minutes", "30"));
            txtMinTopUp.setText(getSetting(conn, "min_topup", "50"));
            txtBonusPct.setText(getSetting(conn, "bonus_pct", "10"));

            for (int i = 0; i < PC_COUNT; i++) {
                String key = "pc" + (i + 1) + "_enabled";
                chkPcEnabled[i].setSelected("1".equals(getSetting(conn, key, "1")));
            }
            chkActivityLogs.setSelected("1".equals(getSetting(conn, "activity_logs", "1")));
        } catch (Exception ignored) { }
    }

    private void saveSettings(boolean showSuccessDialog) {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            String cafeName = txtCafeName.getText().trim();
            if (cafeName.isEmpty()) cafeName = "Internet Cafe";

            String currency = cmbCurrency.getSelectedIndex() == 1 ? "USD" : "PHP";
            String timeFormat = cmbTimeFormat.getSelectedIndex() == 1 ? "12" : "24";

            double normalRate = Double.parseDouble(txtNormalRate.getText().trim());
            double silver = Double.parseDouble(txtSilverPct.getText().trim());
            double gold = Double.parseDouble(txtGoldPct.getText().trim());
            double plat = Double.parseDouble(txtPlatinumPct.getText().trim());
            int autoLogout = Integer.parseInt(txtAutoLogoutMin.getText().trim());
            double minTopUp = Double.parseDouble(txtMinTopUp.getText().trim());
            double bonus = Double.parseDouble(txtBonusPct.getText().trim());

            if (normalRate <= 0) throw new IllegalArgumentException("Normal rate must be > 0");
            if (autoLogout < 0) throw new IllegalArgumentException("Auto logout must be >= 0");

            conn.setAutoCommit(false);
            putSetting(conn, "cafe_name", cafeName);
            putSetting(conn, "currency", currency);
            putSetting(conn, "time_format", timeFormat);
            putSetting(conn, "normal_rate_per_hour", String.valueOf(normalRate));
            putSetting(conn, "silver_discount_pct", String.valueOf(silver));
            putSetting(conn, "gold_discount_pct", String.valueOf(gold));
            putSetting(conn, "platinum_discount_pct", String.valueOf(plat));
            putSetting(conn, "auto_logout_minutes", String.valueOf(autoLogout));
            putSetting(conn, "min_topup", String.valueOf(minTopUp));
            putSetting(conn, "bonus_pct", String.valueOf(bonus));
            for (int i = 0; i < PC_COUNT; i++) {
                String key = "pc" + (i + 1) + "_enabled";
                putSetting(conn, key, chkPcEnabled[i].isSelected() ? "1" : "0");
            }
            putSetting(conn, "activity_logs", chkActivityLogs.isSelected() ? "1" : "0");
            conn.commit();

            if (showSuccessDialog) {
                JOptionPane.showMessageDialog(this, "Settings saved!");
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in pricing fields.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving settings: " + e.getMessage());
        }
    }

    // Keep external "Save" behavior if you re-add a save button later
    private void saveSettings() {
        saveSettings(true);
    }

    private void changeAdminPassword() {
        String oldPw = new String(txtAdminOld.getPassword());
        String newPw = new String(txtAdminNew.getPassword());
        String confPw = new String(txtAdminConfirm.getPassword());

        if (oldPw.trim().isEmpty() || newPw.trim().isEmpty() || confPw.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all password fields.");
            return;
        }
        if (!newPw.equals(confPw)) {
            JOptionPane.showMessageDialog(this, "New password and confirm password do not match.");
            return;
        }
        if (newPw.length() < 4) {
            JOptionPane.showMessageDialog(this, "New password must be at least 4 characters.");
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }

            PreparedStatement check = conn.prepareStatement(
                "SELECT 1 FROM users WHERE username = 'admin' AND password = ?"
            );
            check.setString(1, oldPw);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Old password is incorrect.");
                return;
            }

            PreparedStatement upd = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE username = 'admin'"
            );
            upd.setString(1, newPw);
            int updated = upd.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Admin password updated successfully.");
                txtAdminOld.setText("");
                txtAdminNew.setText("");
                txtAdminConfirm.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update admin password.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void addStaffFlow() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JTextField txtUsername = new JTextField(18);
        JPasswordField txtPassword = new JPasswordField(18);
        JTextField txtEmail = new JTextField(18);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(txtUsername, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txtPassword, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Email:"), c);
        c.gridx = 1; p.add(txtEmail, c);

        int ok = JOptionPane.showConfirmDialog(this, p, "Add Staff (Admin Role)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            PreparedStatement check = conn.prepareStatement("SELECT 1 FROM users WHERE username = ?");
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }
            PreparedStatement pst = conn.prepareStatement("INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'admin')");
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, email);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Staff added (admin role).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}

