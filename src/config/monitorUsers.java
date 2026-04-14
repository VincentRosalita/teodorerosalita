package config;

import config.config;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import main.adminDashboard;

public class monitorUsers extends JFrame {

    private static final double PRICE_PER_HOUR = 15.0;

    private final JLabel statusPill = new JLabel("LIVE");
    private final DefaultTableModel model = new DefaultTableModel();
    private final JTable table = new JTable(model);

    public monitorUsers() {
        buildUi();
        loadMonitorTable();
    }

    private static String formatDuration(int minutes) {
        if (minutes < 0) minutes = 0;
        int hrs = minutes / 60;
        int mins = minutes % 60;
        if (hrs > 0 && mins > 0) return hrs + " hr " + mins + " min";
        if (hrs > 0) return hrs + " hr";
        return mins + " min";
    }

    private void buildUi() {
        setTitle("Monitor Users");
        setSize(980, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color pageBg = new Color(235, 238, 242);
        Color cardBg = Color.WHITE;
        Color headerBg = new Color(20, 20, 20);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel("MONITOR USERS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        statusPill.setOpaque(true);
        statusPill.setHorizontalAlignment(SwingConstants.CENTER);
        statusPill.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusPill.setFont(new Font("Tahoma", Font.BOLD, 12));
        statusPill.setForeground(Color.WHITE);
        statusPill.setBackground(new Color(0, 150, 80));
        header.add(statusPill, BorderLayout.EAST);

        // Card with table
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 214, 220), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        model.setColumnIdentifiers(new String[] {
            "PC No.",
            "Account",
            "Membership",
            "Balance (₱)",
            "Spending (₱)",
            "Remaining Time",
            "Session",
            "Minutes Used",
            "Cost (₱)",
            "Last Tick"
        });

        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(225, 225, 225));
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Tahoma", Font.BOLD, 12));
        th.setPreferredSize(new Dimension(th.getPreferredSize().width, 30));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        card.add(sp, BorderLayout.CENTER);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(pageBg);

        JButton btnRefresh = new JButton("REFRESH");
        JButton btnBack = new JButton("BACK");
        Font btnFont = new Font("Tahoma", Font.BOLD, 11);
        btnRefresh.setFont(btnFont);
        btnBack.setFont(btnFont);
        btnRefresh.setFocusPainted(false);
        btnBack.setFocusPainted(false);

        btnRefresh.addActionListener(e -> loadMonitorTable());
        btnBack.addActionListener(e -> {
            adminDashboard ad = new adminDashboard();
            ad.setVisible(true);
            dispose();
        });

        buttons.add(btnRefresh);
        buttons.add(btnBack);

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void loadMonitorTable() {
        model.setRowCount(0);
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                statusPill.setText("DB OFFLINE");
                statusPill.setBackground(new Color(160, 80, 0));
                return;
            }
            statusPill.setText("LIVE");
            statusPill.setBackground(new Color(0, 150, 80));

            String sql =
                "SELECT u.id AS pc_no, u.username, " +
                "       COALESCE(c.full_name, u.username) AS account_name, " +
                "       COALESCE(ml.name, '-') AS membership_name, " +
                "       COALESCE(c.balance, 0) AS balance, " +
                "       COALESCE(c.total_topup, 0) AS total_topup, " +
                "       cs.id AS session_id, cs.minutes_used, cs.cost, cs.last_tick_ts, cs.end_ts " +
                "FROM users u " +
                "LEFT JOIN customers c ON c.user_id = u.id " +
                "LEFT JOIN membership_levels ml ON ml.id = c.membership_id " +
                "LEFT JOIN ( " +
                "   SELECT s1.* " +
                "   FROM customer_sessions s1 " +
                "   JOIN (SELECT user_id, MAX(id) AS max_id FROM customer_sessions GROUP BY user_id) s2 " +
                "     ON s1.user_id = s2.user_id AND s1.id = s2.max_id " +
                ") cs ON cs.user_id = u.id " +
                "ORDER BY u.id";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                int pcNo = rs.getInt("pc_no");
                String username = rs.getString("username");
                String account = rs.getString("account_name");
                String membership = rs.getString("membership_name");
                double balance = rs.getDouble("balance");
                double totalTopup = rs.getDouble("total_topup");
                double spending = totalTopup - balance;
                if (spending < 0) spending = 0;

                int remainingMinutes = 0;
                if (PRICE_PER_HOUR > 0) remainingMinutes = (int) Math.floor((balance / PRICE_PER_HOUR) * 60.0);

                Object sessionIdObj = rs.getObject("session_id");
                boolean hasSession = sessionIdObj != null;
                boolean ended = rs.getObject("end_ts") != null;
                String sessionStatus = !hasSession ? "none" : (ended ? "stopped" : "running");

                int minutesUsed = hasSession ? rs.getInt("minutes_used") : 0;
                double cost = hasSession ? rs.getDouble("cost") : 0.0;
                String lastTick = hasSession ? String.valueOf(rs.getObject("last_tick_ts")) : "-";

                model.addRow(new Object[] {
                    pcNo,
                    account,
                    membership,
                    String.format("₱%.2f", balance),
                    String.format("₱%.2f", spending),
                    formatDuration(remainingMinutes),
                    sessionStatus,
                    minutesUsed,
                    String.format("₱%.2f", cost),
                    lastTick
                });
            }
        } catch (Exception e) {
            statusPill.setText("ERROR");
            statusPill.setBackground(new Color(160, 0, 0));
        }
    }
}

