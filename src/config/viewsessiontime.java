package config;

import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import main.userDashboard;

public class viewsessiontime extends JFrame {

    private final String username;
    private static final double PRICE_PER_HOUR = 15.0;
    private static final double PRICE_PER_MINUTE = PRICE_PER_HOUR / 60.0;

    private Integer customerId = null;
    private Integer userId = null;
    private Integer openSessionId = null;

    private final JLabel lblAccount = new JLabel("-");
    private final JLabel lblType = new JLabel("-");
    private final JLabel lblBalance = new JLabel("-");
    private final JLabel lblSpending = new JLabel("-");
    private final JLabel lblRemaining = new JLabel("-");
    private final JLabel lblStatus = new JLabel("stopped");

    private final JButton btnStart = new JButton("START SESSION");
    private final JButton btnStop = new JButton("STOP SESSION");
    private final JButton btnRefresh = new JButton("REFRESH");
    private final JButton btnBack = new JButton("BACK");

    private Timer uiTimer;
    private long lastDebitMs = 0;

    public viewsessiontime(String username) {
        this.username = username;
        buildUi();
        loadCustomerContext();
        resumeIfOpenSession();
        refreshLabels();
        ensureRunningSession();
    }

    /**
     * Stop any open session for a username. Used on logout/check-out.
     */
    public static void stopOpenSessionForUser(String username) {
        if (username == null || username.trim().isEmpty()) return;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            PreparedStatement pst = conn.prepareStatement(
                "UPDATE customer_sessions " +
                "SET end_ts = datetime('now') " +
                "WHERE user_id = (SELECT id FROM users WHERE username = ?) AND end_ts IS NULL"
            );
            pst.setString(1, username);
            pst.executeUpdate();
        } catch (Exception ignored) { }
    }

    private static String formatDuration(int minutes) {
        if (minutes < 0) minutes = 0;
        int hrs = minutes / 60;
        int mins = minutes % 60;
        if (hrs > 0 && mins > 0) return hrs + " hr " + mins + " min";
        if (hrs > 0) return hrs + " hr";
        return mins + " min";
    }

    private static JLabel createKeyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(new Color(40, 40, 40));
        return lbl;
    }

    private static void styleValueLabel(JLabel lbl) {
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(new Color(20, 20, 20));
    }

    private void buildUi() {
        setTitle("Session & Time");
        setSize(560, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color pageBg = new Color(235, 238, 242);
        Color cardBg = new Color(255, 255, 255);
        Color headerBg = new Color(20, 20, 20);
        Color headerFg = new Color(255, 255, 255);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel title = new JLabel("SESSION & TIME");
        title.setForeground(headerFg);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JLabel statusPill = new JLabel();
        statusPill.setOpaque(true);
        statusPill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusPill.setFont(new Font("Tahoma", Font.BOLD, 12));
        header.add(statusPill, BorderLayout.EAST);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 214, 220), 1),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        styleValueLabel(lblAccount);
        styleValueLabel(lblType);
        styleValueLabel(lblBalance);
        styleValueLabel(lblSpending);
        styleValueLabel(lblRemaining);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        card.add(createKeyLabel("ACCOUNT :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        card.add(lblAccount, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0; c.fill = GridBagConstraints.NONE;
        card.add(createKeyLabel("TYPE :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        card.add(lblType, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0; c.fill = GridBagConstraints.NONE;
        card.add(createKeyLabel("BALANCE :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        card.add(lblBalance, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0; c.fill = GridBagConstraints.NONE;
        card.add(createKeyLabel("SPENDING :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        card.add(lblSpending, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0; c.fill = GridBagConstraints.NONE;
        card.add(createKeyLabel("REMAINING TIME :"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        card.add(lblRemaining, c);

        JPanel statusRow = new JPanel(new BorderLayout());
        statusRow.setOpaque(false);
        statusRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JLabel statusKey = createKeyLabel("SESSION :");
        statusKey.setForeground(new Color(70, 70, 70));
        statusRow.add(statusKey, BorderLayout.WEST);
        lblStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
        statusRow.add(lblStatus, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setBackground(pageBg);
        buttons.add(btnRefresh);
        buttons.add(btnBack);

        // Start/Stop buttons intentionally not shown in UI
        btnStop.setEnabled(false);

        btnStart.addActionListener(e -> startSession());
        btnStop.addActionListener(e -> stopSession());
        btnRefresh.addActionListener(e -> refreshLabels());
        btnBack.addActionListener(e -> {
            userDashboard ud = new userDashboard(username);
            ud.setVisible(true);
            dispose();
        });

        // Button styling (simple, consistent, still native-feeling)
        Font btnFont = new Font("Tahoma", Font.BOLD, 11);
        for (JButton b : new JButton[] { btnStart, btnStop, btnRefresh, btnBack }) {
            b.setFont(btnFont);
            b.setFocusPainted(false);
        }

        // Compose
        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(card, BorderLayout.CENTER);
        centerWrap.add(statusRow, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        // Keep a reference to the pill via client property, updated by refreshLabels()
        root.putClientProperty("statusPill", statusPill);

        setContentPane(root);
    }

    private void loadCustomerContext() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            String sql =
                "SELECT u.id AS user_id, c.id AS customer_id, c.full_name, c.balance, c.total_topup, ml.name AS membership_name " +
                "FROM users u " +
                "LEFT JOIN customers c ON c.user_id = u.id " +
                "LEFT JOIN membership_levels ml ON c.membership_id = ml.id " +
                "WHERE u.username = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                userId = rs.getInt("user_id");
                int cid = rs.getInt("customer_id");
                if (!rs.wasNull()) customerId = cid;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void resumeIfOpenSession() {
        if (userId == null || customerId == null) return;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            String sql = "SELECT id FROM customer_sessions WHERE user_id = ? AND end_ts IS NULL ORDER BY id DESC LIMIT 1";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                openSessionId = rs.getInt("id");
                startTimers();
                lblStatus.setText("running");
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
            }
        } catch (Exception ignored) { }
    }

    /**
     * If there is no open session yet, create one automatically (no button needed).
     */
    private void ensureRunningSession() {
        if (openSessionId != null) {
            updateStatusPill();
            return;
        }
        if (userId == null || customerId == null) {
            updateStatusPill();
            return;
        }
        // Only auto-start if user has balance
        double balance = getBalance();
        if (balance <= 0) {
            lblStatus.setText("stopped");
            updateStatusPill();
            return;
        }
        startSessionSilently();
    }

    private void startSessionSilently() {
        if (userId == null || customerId == null) return;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            // Prevent multiple open sessions
            PreparedStatement chk = conn.prepareStatement(
                "SELECT id FROM customer_sessions WHERE user_id = ? AND end_ts IS NULL ORDER BY id DESC LIMIT 1"
            );
            chk.setInt(1, userId);
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                openSessionId = rs.getInt(1);
                startTimers();
                lblStatus.setText("running");
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
                refreshLabels();
                return;
            }

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO customer_sessions (customer_id, user_id, start_ts, last_tick_ts, minutes_used, cost) " +
                "VALUES (?, ?, datetime('now'), datetime('now'), 0, 0)",
                java.sql.Statement.RETURN_GENERATED_KEYS
            );
            pst.setInt(1, customerId);
            pst.setInt(2, userId);
            pst.executeUpdate();
            ResultSet keys = pst.getGeneratedKeys();
            if (keys.next()) openSessionId = keys.getInt(1);

            startTimers();
            lblStatus.setText("running");
            btnStart.setEnabled(false);
            btnStop.setEnabled(true);
            refreshLabels();
        } catch (Exception ignored) { }
    }

    private void startSession() {
        if (userId == null) {
            JOptionPane.showMessageDialog(this, "User not found.");
            return;
        }
        if (customerId == null) {
            JOptionPane.showMessageDialog(this, "You are not a customer yet. Ask admin to add you as customer in View Users.");
            return;
        }
        double balance = getBalance();
        if (balance <= 0) {
            JOptionPane.showMessageDialog(this, "No balance. Please top-up first.");
            return;
        }
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            // Prevent multiple open sessions
            String check = "SELECT COUNT(*) FROM customer_sessions WHERE user_id = ? AND end_ts IS NULL";
            PreparedStatement chk = conn.prepareStatement(check);
            chk.setInt(1, userId);
            ResultSet rsc = chk.executeQuery();
            if (rsc.next() && rsc.getInt(1) > 0) {
                resumeIfOpenSession();
                return;
            }

            String sql = "INSERT INTO customer_sessions (customer_id, user_id, start_ts, last_tick_ts, minutes_used, cost) " +
                         "VALUES (?, ?, datetime('now'), datetime('now'), 0, 0)";
            PreparedStatement pst = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            pst.setInt(1, customerId);
            pst.setInt(2, userId);
            pst.executeUpdate();
            ResultSet keys = pst.getGeneratedKeys();
            if (keys.next()) openSessionId = keys.getInt(1);

            startTimers();
            lblStatus.setText("running");
            btnStart.setEnabled(false);
            btnStop.setEnabled(true);
            refreshLabels();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error starting session: " + e.getMessage());
        }
    }

    private void stopSession() {
        if (openSessionId == null) return;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            String sql = "UPDATE customer_sessions SET end_ts = datetime('now') WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, openSessionId);
            pst.executeUpdate();
        } catch (Exception ignored) { }

        stopTimers();
        openSessionId = null;
        lblStatus.setText("stopped");
        btnStart.setEnabled(true);
        btnStop.setEnabled(false);
        refreshLabels();
    }

    private void startTimers() {
        lastDebitMs = System.currentTimeMillis();
        if (uiTimer != null) uiTimer.stop();
        uiTimer = new Timer(1000, e -> tick());
        uiTimer.start();
    }

    private void stopTimers() {
        if (uiTimer != null) {
            uiTimer.stop();
            uiTimer = null;
        }
    }

    private void tick() {
        // Debit every full minute while session is running
        long now = System.currentTimeMillis();
        if (now - lastDebitMs >= 60_000) {
            debitOneMinute();
            lastDebitMs += 60_000;
        }
        // UI refresh occasionally
        if (now % 5_000 < 1_100) {
            refreshLabels();
        }
    }

    private void debitOneMinute() {
        if (customerId == null || openSessionId == null) return;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            conn.setAutoCommit(false);

            // Read current balance
            PreparedStatement balStmt = conn.prepareStatement("SELECT balance FROM customers WHERE id = ?");
            balStmt.setInt(1, customerId);
            ResultSet rs = balStmt.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                return;
            }
            double balance = rs.getDouble(1);
            if (balance < PRICE_PER_MINUTE) {
                // Not enough to continue: set to 0 and stop session
                PreparedStatement up0 = conn.prepareStatement("UPDATE customers SET balance = 0 WHERE id = ?");
                up0.setInt(1, customerId);
                up0.executeUpdate();
                PreparedStatement end = conn.prepareStatement("UPDATE customer_sessions SET end_ts = datetime('now') WHERE id = ?");
                end.setInt(1, openSessionId);
                end.executeUpdate();
                conn.commit();
                SwingUtilitiesInvokeStop();
                return;
            }

            // Deduct from balance
            PreparedStatement upd = conn.prepareStatement("UPDATE customers SET balance = balance - ? WHERE id = ?");
            upd.setDouble(1, PRICE_PER_MINUTE);
            upd.setInt(2, customerId);
            upd.executeUpdate();

            // Update session usage
            PreparedStatement ses = conn.prepareStatement(
                "UPDATE customer_sessions " +
                "SET minutes_used = minutes_used + 1, cost = cost + ?, last_tick_ts = datetime('now') " +
                "WHERE id = ?"
            );
            ses.setDouble(1, PRICE_PER_MINUTE);
            ses.setInt(2, openSessionId);
            ses.executeUpdate();

            conn.commit();
        } catch (Exception ignored) { }
    }

    private void SwingUtilitiesInvokeStop() {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, "Balance is finished. Session stopped.");
            stopSession();
        });
    }

    private double getBalance() {
        if (customerId == null) return 0;
        try (Connection conn = config.connectDB()) {
            if (conn == null) return 0;
            PreparedStatement pst = conn.prepareStatement("SELECT balance FROM customers WHERE id = ?");
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception ignored) { }
        return 0;
    }

    private void refreshLabels() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            String sql =
                "SELECT c.full_name, c.balance, c.total_topup, ml.name AS membership_name " +
                "FROM customers c " +
                "JOIN membership_levels ml ON c.membership_id = ml.id " +
                "JOIN users u ON c.user_id = u.id " +
                "WHERE u.username = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String account = rs.getString("full_name");
                double balance = rs.getDouble("balance");
                double totalTopup = rs.getDouble("total_topup");
                double spending = totalTopup - balance;
                if (spending < 0) spending = 0;
                int remainingMinutes = (int) Math.floor((balance / PRICE_PER_HOUR) * 60.0);
                String membership = rs.getString("membership_name");
                lblAccount.setText(account != null && !account.trim().isEmpty() ? account : username);
                lblType.setText(membership != null && !membership.trim().isEmpty() ? membership : "-");
                lblBalance.setText("₱" + String.format("%.2f", balance));
                lblSpending.setText("₱" + String.format("%.2f", spending));
                lblRemaining.setText(formatDuration(remainingMinutes));
                updateStatusPill();
                return;
            }
            lblAccount.setText(username);
            lblType.setText("Not a customer");
            lblBalance.setText("-");
            lblSpending.setText("-");
            lblRemaining.setText("-");
            updateStatusPill();
        } catch (Exception ignored) { }
    }

    private void updateStatusPill() {
        JPanel root = (JPanel) getContentPane();
        Object pillObj = root.getClientProperty("statusPill");
        if (!(pillObj instanceof JLabel)) return;
        JLabel pill = (JLabel) pillObj;

        boolean running = openSessionId != null && uiTimer != null;
        pill.setText(running ? "RUNNING" : "STOPPED");
        pill.setForeground(new Color(255, 255, 255));
        pill.setBackground(running ? new Color(0, 150, 80) : new Color(140, 140, 140));
    }
}

