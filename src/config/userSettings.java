package config;

import config.config;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import main.userDashboard;

public class userSettings extends JFrame {

    private final String username;

    // Account
    private final JLabel lblBalance = new JLabel("-");
    private final JTextField txtEmail = new JTextField(22);

    // Change password
    private final JPasswordField txtOld = new JPasswordField(18);
    private final JPasswordField txtNew = new JPasswordField(18);
    private final JPasswordField txtConfirm = new JPasswordField(18);

    // Session settings
    private final JCheckBox chkAutoLogout = new JCheckBox("Auto Logout");
    private final JCheckBox chkTimeAlerts = new JCheckBox("Time Alerts");

    // Privacy & security
    private final JCheckBox chkLoginAlerts = new JCheckBox("Login Alerts");

    // Notifications
    private final JCheckBox chkNotifications = new JCheckBox("Enable Notifications");

    // Billing (simple placeholders)
    private final JComboBox<String> cmbPaymentMethod = new JComboBox<>(new String[] { "Cash", "GCash", "PayMaya", "Card" });

    public userSettings(String username) {
        this.username = username;
        buildUi();
        ensureSettingsTable();
        loadAll();
    }

    private static JLabel key(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 11));
        l.setForeground(new Color(40, 40, 40));
        return l;
    }

    private void buildUi() {
        setTitle("Settings");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color pageBg = new Color(235, 238, 242);
        Color cardBg = Color.WHITE;
        Color headerBg = new Color(20, 20, 20);
        Color border = new Color(210, 214, 220);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel title = new JLabel("SETTINGS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JButton btnBack = new JButton("BACK");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> {
            saveToggles(false);
            userDashboard ud = new userDashboard(username);
            ud.setVisible(true);
            dispose();
        });
        header.add(btnBack, BorderLayout.EAST);

        // Main content (scrollable, compact)
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel cardAccount = cardPanel(cardBg, border, "Account Settings");
        JLabel lblUser = new JLabel(username);
        lblUser.setFont(new Font("Tahoma", Font.BOLD, 11));
        addRow(cardAccount, 0, "Username :", lblUser);
        addRow(cardAccount, 1, "Email :", txtEmail);
        JButton btnUpdateProfile = new JButton("UPDATE PROFILE");
        btnUpdateProfile.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnUpdateProfile.setFocusPainted(false);
        btnUpdateProfile.addActionListener(e -> updateProfile());
        addRow(cardAccount, 2, "", wrapRight(btnUpdateProfile));

        JPanel cardPw = cardPanel(cardBg, border, "Change Password");
        addRow(cardPw, 0, "Old password :", txtOld);
        addRow(cardPw, 1, "New password :", txtNew);
        addRow(cardPw, 2, "Confirm :", txtConfirm);
        JButton btnChangePw = new JButton("CHANGE PASSWORD");
        btnChangePw.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnChangePw.setFocusPainted(false);
        btnChangePw.addActionListener(e -> changePassword());
        addRow(cardPw, 3, "", wrapRight(btnChangePw));

        JPanel cardSession = cardPanel(cardBg, border, "Session Settings");
        setToggleStyle(chkAutoLogout);
        setToggleStyle(chkTimeAlerts);
        JPanel sessionToggles = new JPanel(new GridLayout(1, 2, 12, 0));
        sessionToggles.setOpaque(false);
        sessionToggles.add(chkAutoLogout);
        sessionToggles.add(chkTimeAlerts);
        addRow(cardSession, 0, "Options :", sessionToggles);

        JPanel cardBilling = cardPanel(cardBg, border, "Billing");
        lblBalance.setFont(new Font("Tahoma", Font.BOLD, 11));
        addRow(cardBilling, 0, "Balance :", lblBalance);
        addRow(cardBilling, 1, "Payment Methods :", cmbPaymentMethod);

        JPanel cardPrivacy = cardPanel(cardBg, border, "Privacy & Security");
        setToggleStyle(chkLoginAlerts);
        addRow(cardPrivacy, 0, "Login Alerts :", chkLoginAlerts);

        JPanel cardNotif = cardPanel(cardBg, border, "Notifications");
        setToggleStyle(chkNotifications);
        addRow(cardNotif, 0, "Notifications :", chkNotifications);

        GridBagConstraints mc = new GridBagConstraints();
        mc.gridx = 0;
        mc.weightx = 1;
        mc.fill = GridBagConstraints.HORIZONTAL;
        mc.insets = new Insets(0, 0, 10, 0);
        mc.gridy = 0; content.add(cardAccount, mc);
        mc.gridy++; content.add(cardPw, mc);
        mc.gridy++; content.add(cardSession, mc);
        mc.gridy++; content.add(cardBilling, mc);
        mc.gridy++; content.add(cardPrivacy, mc);
        mc.gridy++; content.add(cardNotif, mc);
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

    private void setToggleStyle(JCheckBox cb) {
        cb.setOpaque(false);
        cb.setFont(new Font("Tahoma", Font.BOLD, 11));
    }

    private JPanel wrapRight(JButton btn) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        p.setOpaque(false);
        p.add(btn);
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

    private void addRow(JPanel card, int rowIdx, String k, java.awt.Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        int baseRow = 2 + rowIdx;

        c.gridx = 0;
        c.gridy = baseRow;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel keyLabel = new JLabel(k);
        keyLabel.setFont(new Font("Tahoma", Font.BOLD, 11));
        keyLabel.setForeground(new Color(40, 40, 40));
        card.add(keyLabel, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        card.add(field, c);
    }

    private void changePassword() {
        String oldPw = new String(txtOld.getPassword());
        String newPw = new String(txtNew.getPassword());
        String confPw = new String(txtConfirm.getPassword());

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
                "SELECT 1 FROM users WHERE username = ? AND password = ?"
            );
            check.setString(1, username);
            check.setString(2, oldPw);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Old password is incorrect.");
                return;
            }

            PreparedStatement upd = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE username = ?"
            );
            upd.setString(1, newPw);
            upd.setString(2, username);
            int updated = upd.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Password updated successfully.");
                txtOld.setText("");
                txtNew.setText("");
                txtConfirm.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update password.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void ensureSettingsTable() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS app_settings (" +
                "  key TEXT PRIMARY KEY, " +
                "  value TEXT" +
                ")"
            );
        } catch (Exception ignored) { }
    }

    private String userKey(String key) {
        return "user." + username + "." + key;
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

    private void loadAll() {
        loadProfile();
        loadBalance();
        loadToggles();
    }

    private void loadProfile() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            PreparedStatement pst = conn.prepareStatement("SELECT email FROM users WHERE username = ?");
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                txtEmail.setText(rs.getString("email"));
            }
        } catch (Exception ignored) { }
    }

    private void updateProfile() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email cannot be empty.");
            return;
        }
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            PreparedStatement pst = conn.prepareStatement("UPDATE users SET email = ? WHERE username = ?");
            pst.setString(1, email);
            pst.setString(2, username);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile updated.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadBalance() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            String sql =
                "SELECT c.balance " +
                "FROM customers c " +
                "JOIN users u ON c.user_id = u.id " +
                "WHERE u.username = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                double bal = rs.getDouble(1);
                lblBalance.setText("₱" + String.format("%.2f", bal));
            } else {
                lblBalance.setText("-");
            }
        } catch (Exception ignored) { }
    }

    private void loadToggles() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            chkAutoLogout.setSelected("1".equals(getSetting(conn, userKey("auto_logout"), "0")));
            chkTimeAlerts.setSelected("1".equals(getSetting(conn, userKey("time_alerts"), "1")));
            chkLoginAlerts.setSelected("1".equals(getSetting(conn, userKey("login_alerts"), "1")));
            chkNotifications.setSelected("1".equals(getSetting(conn, userKey("notifications"), "1")));
            String pm = getSetting(conn, userKey("payment_method"), "Cash");
            cmbPaymentMethod.setSelectedItem(pm);
        } catch (Exception ignored) { }
    }

    private void saveToggles(boolean showDialog) {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            conn.setAutoCommit(false);
            putSetting(conn, userKey("auto_logout"), chkAutoLogout.isSelected() ? "1" : "0");
            putSetting(conn, userKey("time_alerts"), chkTimeAlerts.isSelected() ? "1" : "0");
            putSetting(conn, userKey("login_alerts"), chkLoginAlerts.isSelected() ? "1" : "0");
            putSetting(conn, userKey("notifications"), chkNotifications.isSelected() ? "1" : "0");
            putSetting(conn, userKey("payment_method"), String.valueOf(cmbPaymentMethod.getSelectedItem()));
            conn.commit();
            if (showDialog) JOptionPane.showMessageDialog(this, "Settings saved.");
        } catch (Exception ignored) { }
    }
}

