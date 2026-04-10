package mysystem;

import config.AppTheme;
import config.AuthGuard;
import config.DBConnection;
import config.DatabaseSetup;
import config.UserSession;
import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * User: product ratings history.
 */
public class userratings extends javax.swing.JFrame {

    private Color defaultColor = AppTheme.NAV_BUTTON_BG;
    private Color activeColor = AppTheme.ACCENT;
    private JTable ratingsTable;

    public userratings() {
        initComponents();
        AppTheme.styleSidebarPanel(jPanel1);
        AppTheme.styleContentPanel(jPanel2);
        getContentPane().setBackground(AppTheme.CONTENT_BG);
        jPanel2.setBackground(AppTheme.CONTENT_BG);
        JButton[] navBtns = {trackorder, products, orders, ratings, logout};
        for (JButton btn : navBtns) {
            AppTheme.styleNavButton(btn, false);
        }
        AppTheme.styleNavButton(logout, true);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        AuthGuard.protectUser(this);
        setTitle("Urban Clothing - Ratings");
        DatabaseSetup.ensureSchema();

        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Product", "Rating", "Review", "Date"});
        ratingsTable = new JTable(model);
        AppTheme.styleTable(ratingsTable);
        jPanel2.removeAll();
        jPanel2.setLayout(new BorderLayout(8, 8));
        JLabel lbl = new JLabel("Your ratings");
        lbl.setFont(AppTheme.FONT_TITLE);
        lbl.setForeground(AppTheme.TEXT_PRIMARY);
        lbl.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 4, 8));
        jPanel2.add(lbl, BorderLayout.NORTH);
        jPanel2.add(new JScrollPane(ratingsTable), BorderLayout.CENTER);
        jPanel2.revalidate();
        jPanel2.repaint();
        loadRatings();
    }

    private void loadRatings() {
        DefaultTableModel model = (DefaultTableModel) ratingsTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT product_name, rating, review, created_at FROM tbl_ratings WHERE user_id = ? ORDER BY id DESC";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, UserSession.id);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getString("product_name"),
                            rs.getInt("rating"),
                            rs.getString("review") != null ? rs.getString("review") : "",
                            rs.getString("created_at") != null ? rs.getString("created_at") : ""
                        });
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void resetMenuColors() {
        JButton[] buttons = {trackorder, products, orders, ratings, logout};
        for (JButton btn : buttons) {
            AppTheme.styleNavButtonDefaults(btn, btn == logout);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        products = new javax.swing.JButton();
        orders = new javax.swing.JButton();
        ratings = new javax.swing.JButton();
        logout = new javax.swing.JButton();
        trackorder = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(46, 16, 92));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(240, 240, 240));
        jLabel2.setText("Ratings");

        products.setText("Products");
        products.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                productsActionPerformed(evt);
            }
        });

        orders.setText("Orders");
        orders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ordersActionPerformed(evt);
            }
        });

        ratings.setText("Ratings");
        ratings.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ratingsActionPerformed(evt);
            }
        });

        logout.setText("LOG OUT");
        logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutActionPerformed(evt);
            }
        });

        trackorder.setText("User Profile");
        trackorder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                trackorderActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(61, 61, 61)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, 139, Short.MAX_VALUE)
                    .addComponent(ratings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(orders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(products, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(trackorder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2))
                .addContainerGap(70, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(40, 40, 40)
                .addComponent(trackorder, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(products, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ratings, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 120, Short.MAX_VALUE)
                .addComponent(logout, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 270, 570));

        jPanel2.setBackground(new java.awt.Color(13, 13, 18));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 710, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 570, Short.MAX_VALUE)
        );

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 0, 710, 570));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void productsActionPerformed(java.awt.event.ActionEvent evt) {
        new customertransaction().setVisible(true);
        this.dispose();
    }

    private void ordersActionPerformed(java.awt.event.ActionEvent evt) {
        new trackorder().setVisible(true);
        this.dispose();
    }

    private void ratingsActionPerformed(java.awt.event.ActionEvent evt) {
        resetMenuColors();
        ratings.setBackground(activeColor);
    }

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            UserSession.clear();
            new login().setVisible(true);
            this.dispose();
        }
    }

    private void trackorderActionPerformed(java.awt.event.ActionEvent evt) {
        new userprofile().setVisible(true);
        this.dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton logout;
    private javax.swing.JButton orders;
    private javax.swing.JButton products;
    private javax.swing.JButton ratings;
    private javax.swing.JButton trackorder;
    // End of variables declaration//GEN-END:variables
}
