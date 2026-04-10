package mysystem;

import config.AppTheme;
import config.AuthGuard;
import config.DBConnection;
import config.DatabaseSetup;
import config.UserSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Admin view of customer ratings and feedback.
 */
public class AdminRatings extends JFrame {

    private JTable ratingsTable;

    public AdminRatings() {
        DatabaseSetup.ensureSchema();
        initUi();
        loadRatings();
        AuthGuard.protectAdmin(this);
        setTitle("Urban Clothing - Ratings (Admin)");
    }

    private void initUi() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().setBackground(AppTheme.CONTENT_BG);

        JPanel jPanel1 = new JPanel();
        jPanel1.setBackground(AppTheme.SIDEBAR_BG);
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        JLabel jLabel2 = new JLabel("Ratings");
        jLabel2.setFont(AppTheme.FONT_TITLE);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, 200, 30));

        JButton dashboardBtn = new JButton("Dashboard");
        JButton productsBtn = new JButton("Products");
        JButton ordersBtn = new JButton("Orders");
        JButton ratingsBtn = new JButton("Ratings");
        JButton customersBtn = new JButton("Customers");
        JButton manageBtn = new JButton("Manage User");
        JButton logoutBtn = new JButton("LOG OUT");

        int y = 60;
        int step = 48;
        jPanel1.add(dashboardBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(productsBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(ordersBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(ratingsBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(customersBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(manageBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));
        y += step;
        jPanel1.add(logoutBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, y, 200, 40));

        AppTheme.styleNavButton(dashboardBtn, false);
        AppTheme.styleNavButton(productsBtn, false);
        AppTheme.styleNavButton(ordersBtn, false);
        AppTheme.styleNavButton(ratingsBtn, false);
        AppTheme.styleNavButton(customersBtn, false);
        AppTheme.styleNavButton(manageBtn, false);
        AppTheme.styleNavButton(logoutBtn, true);
        ratingsBtn.setBackground(AppTheme.ACCENT);

        dashboardBtn.addActionListener(e -> { new dashboard().setVisible(true); dispose(); });
        productsBtn.addActionListener(e -> { new products().setVisible(true); dispose(); });
        ordersBtn.addActionListener(e -> { new AdminOrders().setVisible(true); dispose(); });
        ratingsBtn.addActionListener(e -> loadRatings());
        customersBtn.addActionListener(e -> { new AdminCustomerActivity().setVisible(true); dispose(); });
        manageBtn.addActionListener(e -> { new manageuser().setVisible(true); dispose(); });
        logoutBtn.addActionListener(e -> doLogout());

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 250, 570));
        AppTheme.styleSidebarPanel(jPanel1);

        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID", "Order ID", "Customer", "Email", "Product", "Rating", "Review", "Date"});
        ratingsTable = new JTable(model);
        AppTheme.styleTable(ratingsTable);

        JScrollPane scroll = new JScrollPane(ratingsTable);
        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        JPanel right = new JPanel();
        right.setBackground(AppTheme.CONTENT_BG);
        right.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        right.add(scroll, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 16, 668, 528));
        getContentPane().add(right, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 0, 730, 570));

        pack();
        setLocationRelativeTo(null);
    }

    private void loadRatings() {
        DefaultTableModel model = (DefaultTableModel) ratingsTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT rt.id, rt.order_id, rt.user_id, "
                    + "TRIM(COALESCE(r.f_name,'') || ' ' || COALESCE(r.l_name,'')) AS cust_name, "
                    + "COALESCE(r.email,'') AS email, rt.product_name, rt.rating, rt.review, rt.created_at "
                    + "FROM tbl_ratings rt "
                    + "LEFT JOIN tbl_register r ON rt.user_id = r.r_id "
                    + "ORDER BY rt.id DESC";
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("cust_name");
                    if (name == null || name.trim().isEmpty()) {
                        name = "User ID " + rs.getInt("user_id");
                    }
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("order_id"),
                        name.trim(),
                        rs.getString("email") != null ? rs.getString("email") : "",
                        rs.getString("product_name"),
                        rs.getInt("rating"),
                        rs.getString("review") != null ? rs.getString("review") : "",
                        rs.getString("created_at") != null ? rs.getString("created_at") : ""
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void doLogout() {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            UserSession.clear();
            new login().setVisible(true);
            dispose();
        }
    }
}
