/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package main;

import config.viewsessiontime;
import config.config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author Renato Masangcay
 */
public class profileInfo extends javax.swing.JFrame {
    
    private String username;

    /**
     * Creates new form profileInfo
     */
    public profileInfo() {
        initComponents();
        initProfileLabels();
        centerWindow();
    }
    
    /**
     * Creates new form profileInfo with username
     */
    public profileInfo(String username) {
        this.username = username;
        initComponents();
        initProfileLabels();
        initViewSessionTimeListener();
        loadUserInfo();
        centerWindow();
    }

    /**
     * Center this window on the screen
     */
    private void centerWindow() {
        setLocationRelativeTo(null);
    }
    
    /**
     * Initialize profile value labels (not in form) and BACK button listener
     */
    private void initProfileLabels() {
        jLabelIdValue = new javax.swing.JLabel();
        jLabelUsernameValue = new javax.swing.JLabel();
        jLabelEmailValue = new javax.swing.JLabel();
        jLabelRoleValue = new javax.swing.JLabel();
        jLabelIdValue.setFont(new java.awt.Font("Tahoma", 0, 14));
        jLabelUsernameValue.setFont(new java.awt.Font("Tahoma", 0, 14));
        jLabelEmailValue.setFont(new java.awt.Font("Tahoma", 0, 14));
        jLabelRoleValue.setFont(new java.awt.Font("Tahoma", 0, 14));
        // Ensure the white panel is visible and hosts the profile info
        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.removeAll();
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        // Optional title centered at the top of the white panel
        javax.swing.JLabel titleLabel = new javax.swing.JLabel("PROFILE INFORMATION", javax.swing.SwingConstants.CENTER);
        titleLabel.setFont(new java.awt.Font("Tahoma", 1, 18));
        jPanel4.add(titleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 350, 30));

        // Place the labels roughly in the center of the white panel
        int labelX = 40;
        int valueX = 150;
        int startY = 110;
        int rowHeight = 40;

        jPanel4.add(new javax.swing.JLabel("ID:"), new org.netbeans.lib.awtextra.AbsoluteConstraints(labelX, startY, 100, 25));
        jPanel4.add(jLabelIdValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(valueX, startY, 220, 25));

        jPanel4.add(new javax.swing.JLabel("Username:"), new org.netbeans.lib.awtextra.AbsoluteConstraints(labelX, startY + rowHeight, 100, 25));
        jPanel4.add(jLabelUsernameValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(valueX, startY + rowHeight, 220, 25));

        jPanel4.add(new javax.swing.JLabel("Email:"), new org.netbeans.lib.awtextra.AbsoluteConstraints(labelX, startY + 2 * rowHeight, 100, 25));
        jPanel4.add(jLabelEmailValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(valueX, startY + 2 * rowHeight, 220, 25));

        jPanel4.add(new javax.swing.JLabel("Role:"), new org.netbeans.lib.awtextra.AbsoluteConstraints(labelX, startY + 3 * rowHeight, 100, 25));
        jPanel4.add(jLabelRoleValue, new org.netbeans.lib.awtextra.AbsoluteConstraints(valueX, startY + 3 * rowHeight, 220, 25));

        jPanel4.revalidate();
        jPanel4.repaint();
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });
    }

    private void initViewSessionTimeListener() {
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (username != null) {
                    viewsessiontime vst = new viewsessiontime(username);
                    vst.setVisible(true);
                    profileInfo.this.dispose();
                } else {
                    javax.swing.JOptionPane.showMessageDialog(profileInfo.this, "User information not available!");
                }
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
    }
    
    /**
     * Loads user information from database and displays it
     */
    private void loadUserInfo() {
        if (username == null || username.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "User information not available!");
            return;
        }
        
        try (Connection conn = config.connectDB()) {
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Database connection failed!");
                return;
            }
            
            String sql = "SELECT id, username, email, role FROM users WHERE username = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                jLabelIdValue.setText(String.valueOf(rs.getInt("id")));
                jLabelUsernameValue.setText(rs.getString("username"));
                jLabelEmailValue.setText(rs.getString("email"));
                jLabelRoleValue.setText(rs.getString("role"));
            } else {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "User not found in database!");
            }
            rs.close();
            pst.close();
            
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Error loading user information: " + e.getMessage());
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
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 153, 153));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(51, 51, 51));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("USER DASHBOARD");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1070, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1070, -1));

        jPanel3.setBackground(new java.awt.Color(102, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText(" View Session & Time");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 210, 80));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("SETTINGS");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 210, 80));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("BACK");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 430, 210, 80));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Profile Info");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 210, 80));

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("RECHARGE CARD");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 210, 210, 80));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 60, 210, 550));

        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 110, 370, 450));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/intercafe.jpg"))); // NOI18N
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 70, 800, 520));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 575, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        if (username != null) {
            userDashboard ud = new userDashboard(username);
            ud.setVisible(true);
            this.dispose();
        } else {
            userDashboard ud = new userDashboard();
            ud.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_jLabel5MouseClicked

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
            java.util.logging.Logger.getLogger(profileInfo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(profileInfo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(profileInfo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(profileInfo.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new profileInfo().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    // End of variables declaration//GEN-END:variables

    // Profile display labels (initialized in initProfileLabels)
    private javax.swing.JLabel jLabelIdValue;
    private javax.swing.JLabel jLabelUsernameValue;
    private javax.swing.JLabel jLabelEmailValue;
    private javax.swing.JLabel jLabelRoleValue;
}
