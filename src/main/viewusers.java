/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package main;

import config.adminSettings;
import config.config;
import config.monitorUsers;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 *
 * @author Renato Masangcay
 */
public class viewusers extends javax.swing.JFrame {

    /**
     * Creates new form viewusers
     */
    public viewusers() {
        initComponents();
        initViewUsersListeners();
        loadUsersTable();
    }

    /**
     * Wire BACK label to return to adminDashboard and set cursor hints
     */
    private void initViewUsersListeners() {
        // BACK
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel5.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });

        // MEMBERSHIPS
        jLabel3.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                adminDashboard ad = new adminDashboard();
                ad.setVisible(true);
                viewusers.this.dispose();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });

        // MONITOR USERS
        jLabel4.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                monitorUsers mu = new monitorUsers();
                mu.setVisible(true);
                viewusers.this.dispose();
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
                viewusers.this.dispose();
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
    }
    
    /**
     * Loads users from database and populates the table
     */
    private void loadUsersTable() {
        DefaultTableModel model = (DefaultTableModel) usertable.getModel();
        model.setRowCount(0); // Clear existing data
        
        // Set column names (Customer = has membership; Card No. = customer id for admin top-up)
        String[] columnNames = {"ID", "Username", "Email", "Role", "Customer", "Card No."};
        model.setColumnIdentifiers(columnNames);
        
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database connection failed!");
                return;
            }
            
            String sql = "SELECT u.id, u.username, u.email, u.role, " +
                "c.id AS customer_id " +
                "FROM users u " +
                "LEFT JOIN customers c ON c.user_id = u.id " +
                "ORDER BY u.id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int custId = rs.getInt("customer_id");
                if (rs.wasNull()) custId = -1;
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("role"),
                    custId > 0 ? "Yes" : "No",
                    custId > 0 ? String.valueOf(custId) : "-"
                };
                model.addRow(row);
            }
            
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading users: " + e.getMessage());
        }
    }

    /**
     * Adds the selected user as a customer so they can access membership and View Balance.
     */
    private void addSelectedUserAsCustomer() {
        int row = usertable.getSelectedRow();
        if (row < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Please select a user first.", "No selection", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        int userId = (Integer) usertable.getValueAt(row, 0);
        String username = (String) usertable.getValueAt(row, 1);
        String customerCol = (String) usertable.getValueAt(row, 4);
        if ("Yes".equals(customerCol)) {
            javax.swing.JOptionPane.showMessageDialog(this, "This user is already a customer.", "Already customer", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            String sql = "INSERT INTO customers (full_name, membership_id, balance, user_id) VALUES (?, 1, 0, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setInt(2, userId);
            pst.executeUpdate();
            loadUsersTable();
            javax.swing.JOptionPane.showMessageDialog(this, "User \"" + username + "\" is now a customer. They can access View Balance in the user dashboard.", "Added as customer", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private Integer getSelectedUserId() {
        int row = usertable.getSelectedRow();
        if (row < 0) return null;
        Object idObj = usertable.getValueAt(row, 0);
        if (idObj instanceof Integer) return (Integer) idObj;
        try {
            return Integer.parseInt(String.valueOf(idObj));
        } catch (Exception e) {
            return null;
        }
    }

    private void createUserFlow() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JTextField txtUsername = new JTextField(18);
        JPasswordField txtPassword = new JPasswordField(18);
        JTextField txtEmail = new JTextField(18);
        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "user", "admin" });

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(txtUsername, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txtPassword, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Email:"), c);
        c.gridx = 1; p.add(txtEmail, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Role:"), c);
        c.gridx = 1; p.add(cmbRole, c);

        int ok = JOptionPane.showConfirmDialog(this, p, "Create User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        String role = String.valueOf(cmbRole.getSelectedItem());

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Missing fields", JOptionPane.WARNING_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Username already exists.", "Duplicate", JOptionPane.WARNING_MESSAGE);
                return;
            }

            PreparedStatement pst = conn.prepareStatement("INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)");
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, email);
            pst.setString(4, role);
            pst.executeUpdate();

            loadUsersTable();
            JOptionPane.showMessageDialog(this, "User created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error creating user: " + e.getMessage());
        }
    }

    private void updateUserFlow() {
        Integer userId = getSelectedUserId();
        if (userId == null) {
            JOptionPane.showMessageDialog(this, "Please select a user first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] options = { "Update user info", "Add as customer", "Cancel" };
        int choice = JOptionPane.showOptionDialog(
            this,
            "What do you want to do?",
            "Update",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
        if (choice == 1) {
            addSelectedUserAsCustomer();
            return;
        }
        if (choice != 0) return;

        // Current values from table
        int row = usertable.getSelectedRow();
        String currentUsername = String.valueOf(usertable.getValueAt(row, 1));
        String currentEmail = String.valueOf(usertable.getValueAt(row, 2));
        String currentRole = String.valueOf(usertable.getValueAt(row, 3));

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JTextField txtEmail = new JTextField(currentEmail, 18);
        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "user", "admin" });
        cmbRole.setSelectedItem(currentRole == null ? "user" : currentRole);
        JPasswordField txtNewPassword = new JPasswordField(18);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(new JLabel(currentUsername), c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Email:"), c);
        c.gridx = 1; p.add(txtEmail, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Role:"), c);
        c.gridx = 1; p.add(cmbRole, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("New password (optional):"), c);
        c.gridx = 1; p.add(txtNewPassword, c);

        int ok = JOptionPane.showConfirmDialog(this, p, "Update User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String email = txtEmail.getText().trim();
        String role = String.valueOf(cmbRole.getSelectedItem());
        String newPw = new String(txtNewPassword.getPassword()).trim();
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email cannot be empty.", "Invalid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            if (newPw.isEmpty()) {
                PreparedStatement pst = conn.prepareStatement("UPDATE users SET email = ?, role = ? WHERE id = ?");
                pst.setString(1, email);
                pst.setString(2, role);
                pst.setInt(3, userId);
                pst.executeUpdate();
            } else {
                PreparedStatement pst = conn.prepareStatement("UPDATE users SET email = ?, role = ?, password = ? WHERE id = ?");
                pst.setString(1, email);
                pst.setString(2, role);
                pst.setString(3, newPw);
                pst.setInt(4, userId);
                pst.executeUpdate();
            }
            loadUsersTable();
            JOptionPane.showMessageDialog(this, "User updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating user: " + e.getMessage());
        }
    }

    private void deleteUserFlow() {
        Integer userId = getSelectedUserId();
        if (userId == null) {
            JOptionPane.showMessageDialog(this, "Please select a user first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = usertable.getSelectedRow();
        String username = String.valueOf(usertable.getValueAt(row, 1));

        int ok = JOptionPane.showConfirmDialog(
            this,
            "Delete user \"" + username + "\"?\n\nThis will also delete their customer record and sessions (if any).",
            "Confirm delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            conn.setAutoCommit(false);

            PreparedStatement delSessions = conn.prepareStatement("DELETE FROM customer_sessions WHERE user_id = ?");
            delSessions.setInt(1, userId);
            delSessions.executeUpdate();

            PreparedStatement delCustomers = conn.prepareStatement("DELETE FROM customers WHERE user_id = ?");
            delCustomers.setInt(1, userId);
            delCustomers.executeUpdate();

            PreparedStatement delUser = conn.prepareStatement("DELETE FROM users WHERE id = ?");
            delUser.setInt(1, userId);
            delUser.executeUpdate();

            conn.commit();
            loadUsersTable();
            JOptionPane.showMessageDialog(this, "User deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
        }
    }

    private void retrieveAccountFlow() {
        Integer userId = getSelectedUserId();
        String uname = null;

        if (userId != null) {
            int row = usertable.getSelectedRow();
            uname = String.valueOf(usertable.getValueAt(row, 1));
        } else {
            uname = JOptionPane.showInputDialog(this, "Enter username to recover:", "Retrieve Account", JOptionPane.QUESTION_MESSAGE);
            if (uname == null) return;
            uname = uname.trim();
            if (uname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username is required.", "Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Look up user id by username
            try (Connection conn = config.connectDB()) {
                if (conn == null) {
                    JOptionPane.showMessageDialog(this, "Database connection failed!");
                    return;
                }
                PreparedStatement pst = conn.prepareStatement("SELECT id FROM users WHERE username = ?");
                pst.setString(1, uname);
                ResultSet rs = pst.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, "User not found.", "Not found", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                userId = rs.getInt(1);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                return;
            }
        }

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JPasswordField txtNew = new JPasswordField(18);
        JPasswordField txtConfirm = new JPasswordField(18);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(new JLabel(uname), c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("New password:"), c);
        c.gridx = 1; p.add(txtNew, c);
        c.gridx = 0; c.gridy++; p.add(new JLabel("Confirm password:"), c);
        c.gridx = 1; p.add(txtConfirm, c);

        int ok = JOptionPane.showConfirmDialog(this, p, "Retrieve Account (Reset Password)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String newPw = new String(txtNew.getPassword()).trim();
        String confPw = new String(txtConfirm.getPassword()).trim();
        if (newPw.isEmpty() || confPw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the new password and confirm it.", "Missing", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPw.equals(confPw)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newPw.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Invalid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed!");
                return;
            }
            PreparedStatement pst = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?");
            pst.setString(1, newPw);
            pst.setInt(2, userId);
            int updated = pst.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Account recovered. Password has been reset.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsersTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to reset password.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        usertable = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("VIEW USERS");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 840, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1050, -1));

        jPanel3.setBackground(new java.awt.Color(102, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("MONITOR USERS");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 200, 80));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("BACK");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 370, 200, 70));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("SETTINGS");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 210, 200, 80));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("MEMBERSHIPS");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 200, 80));

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("VIEW USERS");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 200, 80));

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("PAYMENTS");
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 270, 200, 80));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 200, 440));

        jScrollPane1.setToolTipText("");

        usertable.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(usertable);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 240, 640, 300));

        jButton1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton1.setText("DELETE");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 130, 140, 80));

        jButton2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton2.setText("CREATE");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 130, 140, 80));

        jButton8.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton8.setText("RETRIEVE");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton8, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 130, 140, 80));

        jButton9.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton9.setText("UPDATE");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton9, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 130, 140, 80));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 840, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 539, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        adminDashboard ad = new adminDashboard();
        ad.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jLabel5MouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        deleteUserFlow();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        createUserFlow();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        retrieveAccountFlow();
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        updateUserFlow();
    }//GEN-LAST:event_jButton9ActionPerformed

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
            java.util.logging.Logger.getLogger(viewusers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(viewusers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(viewusers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(viewusers.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            new viewusers().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable usertable;
    // End of variables declaration//GEN-END:variables
}
