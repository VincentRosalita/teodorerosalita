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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import main.userDashboard;

public class rechargeCard extends JFrame {

    private final String username;
    private final JTextField txtCardNumber = new JTextField(20);
    private final JPasswordField txtCardPassword = new JPasswordField(20);

    public rechargeCard(String username) {
        this.username = username;
        buildUi();
        ensureVipCardsTable();
    }

    private void buildUi() {
        setTitle("Recharge Card");
        setSize(680, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color pageBg = new Color(235, 238, 242);
        Color headerBg = new Color(20, 20, 20);
        Color cardBg = Color.WHITE;
        Color border = new Color(210, 214, 220);
        Font labelFont = new Font("Tahoma", Font.BOLD, 12);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(pageBg);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerBg);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel("RECHARGE CARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JButton btnBack = new JButton("BACK");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> goBack());

        headerRight.add(btnBack);
        header.add(headerRight, BorderLayout.EAST);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        JLabel lblCardNo = new JLabel("Card Number");
        lblCardNo.setFont(labelFont);
        card.add(lblCardNo, c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        card.add(txtCardNumber, c);

        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        JLabel lblPw = new JLabel("Password");
        lblPw.setFont(labelFont);
        card.add(lblPw, c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        card.add(txtCardPassword, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 8));
        actions.setOpaque(false);
        JButton btnCancel = new JButton("CANCEL");
        JButton btnConfirm = new JButton("CONFIRM");
        btnCancel.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnConfirm.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnCancel.setFocusPainted(false);
        btnConfirm.setFocusPainted(false);
        btnCancel.addActionListener(e -> goBack());
        btnConfirm.addActionListener(e -> confirmRecharge());
        actions.add(btnCancel);
        actions.add(btnConfirm);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        card.add(actions, c);

        centerWrap.add(card);
        root.add(header, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void ensureVipCardsTable() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                return;
            }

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

            // Best-effort: if the table exists but missing columns, try to add them.
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN is_used INTEGER DEFAULT 0"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_by_customer_id INTEGER"); } catch (Exception ignored) { }
            try { conn.createStatement().execute("ALTER TABLE vip_cards ADD COLUMN used_at TEXT"); } catch (Exception ignored) { }
        } catch (Exception ex) {
            // keep UI clean; errors are handled on action
        }
    }

    private void confirmRecharge() {
        String cardNumber = txtCardNumber.getText().trim();
        String cardPassword = new String(txtCardPassword.getPassword()).trim();

        if (username == null || username.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "User information not available.");
            return;
        }
        if (cardNumber.isEmpty() || cardPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter card number and password.");
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            conn.setAutoCommit(false);

            PreparedStatement userPst = conn.prepareStatement(
                "SELECT id FROM users WHERE username = ?"
            );
            userPst.setString(1, username);
            ResultSet urs = userPst.executeQuery();
            if (!urs.next()) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "User not found.");
                return;
            }
            int userId = urs.getInt("id");

            PreparedStatement customerPst = conn.prepareStatement(
                "SELECT id FROM customers WHERE user_id = ?"
            );
            customerPst.setInt(1, userId);
            ResultSet crs = customerPst.executeQuery();
            if (!crs.next()) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "No customer profile linked to this account.");
                return;
            }
            int customerId = crs.getInt("id");

            PreparedStatement cardPst = conn.prepareStatement(
                "SELECT id, tier_name, customer_id AS vip_customer_id, is_used " +
                "FROM vip_cards WHERE card_no = ? AND card_password = ?"
            );
            cardPst.setString(1, cardNumber);
            cardPst.setString(2, cardPassword);
            ResultSet cardRs = cardPst.executeQuery();
            if (!cardRs.next()) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Invalid card number or password.");
                return;
            }

            int vipCardId = cardRs.getInt("id");
            String tierName = cardRs.getString("tier_name");
            int vipCustomerId = cardRs.getInt("vip_customer_id");
            int isUsed = cardRs.getInt("is_used");
            if (isUsed == 1) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "This recharge card is already used.");
                return;
            }

            if (vipCustomerId != customerId) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "This VIP card does not belong to your account.");
                return;
            }

            double amount = amountFromTierName(tierName);
            if (amount <= 0) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Unknown VIP card tier. Please contact admin.");
                return;
            }

            PreparedStatement updBalance = conn.prepareStatement(
                "UPDATE customers SET balance = balance + ?, total_topup = total_topup + ? WHERE id = ?"
            );
            updBalance.setDouble(1, amount);
            updBalance.setDouble(2, amount);
            updBalance.setInt(3, customerId);
            updBalance.executeUpdate();

            PreparedStatement markCard = conn.prepareStatement(
                "UPDATE vip_cards SET is_used = 1, used_by_customer_id = ?, used_at = datetime('now', 'localtime') WHERE id = ?"
            );
            markCard.setInt(1, customerId);
            markCard.setInt(2, vipCardId);
            markCard.executeUpdate();

            conn.commit();

            JOptionPane.showMessageDialog(this, "Recharge successful! Amount added: PHP " + String.format("%.2f", amount));
            goBack();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Recharge failed: " + ex.getMessage());
        }
    }

    private static double amountFromTierName(String tierName) {
        if (tierName == null) return -1;
        if (tierName.equalsIgnoreCase("Silver VIP Card")) return 150.0;
        if (tierName.equalsIgnoreCase("Gold VIP Card")) return 200.0;
        if (tierName.equalsIgnoreCase("Platinum VIP Card")) return 250.0;
        // Fallback: match partial strings
        String t = tierName.toLowerCase();
        if (t.contains("silver")) return 150.0;
        if (t.contains("gold")) return 200.0;
        if (t.contains("platinum")) return 250.0;
        return -1;
    }

    private void goBack() {
        userDashboard ud = new userDashboard(username);
        ud.setVisible(true);
        dispose();
    }
}
