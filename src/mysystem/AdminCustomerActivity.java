package mysystem;

import config.AppTheme;
import config.AuthGuard;
import config.DBConnection;
import config.DatabaseSetup;
import config.UserSession;
import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Admin: who ordered products and checkout history (distinct from Manage User).
 */
public class AdminCustomerActivity extends JFrame {

    private JTable ordersTable;
    private JTable checkoutTable;

    public AdminCustomerActivity() {
        DatabaseSetup.ensureSchema();
        initUi();
        AuthGuard.protectAdmin(this);
        setTitle("Urban Clothing - Customers (Orders & Checkout)");
        loadOrdersTab();
        loadCheckoutTab();
    }

    private void initUi() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().setBackground(AppTheme.CONTENT_BG);

        JPanel jPanel1 = new JPanel();
        jPanel1.setBackground(AppTheme.SIDEBAR_BG);
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        JLabel jLabel2 = new JLabel("Customers");
        jLabel2.setFont(AppTheme.FONT_TITLE);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, 200, 30));

        JButton dashboardBtn = addNav("Dashboard");
        JButton productsBtn = addNav("Products");
        JButton ordersBtn = addNav("Orders");
        JButton ratingsBtn = addNav("Ratings");
        JButton customersBtn = addNav("Customers");
        JButton manageBtn = addNav("Manage User");
        JButton logoutBtn = addNav("LOG OUT");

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
        customersBtn.setBackground(AppTheme.ACCENT);

        dashboardBtn.addActionListener(e -> { new dashboard().setVisible(true); dispose(); });
        productsBtn.addActionListener(e -> { new products().setVisible(true); dispose(); });
        ordersBtn.addActionListener(e -> { new AdminOrders().setVisible(true); dispose(); });
        ratingsBtn.addActionListener(e -> { new AdminRatings().setVisible(true); dispose(); });
        customersBtn.addActionListener(e -> { loadOrdersTab(); loadCheckoutTab(); });
        manageBtn.addActionListener(e -> { new manageuser().setVisible(true); dispose(); });
        logoutBtn.addActionListener(e -> doLogout());

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 250, 570));
        AppTheme.styleSidebarPanel(jPanel1);

        DefaultTableModel ordersModel = new DefaultTableModel();
        ordersModel.setColumnIdentifiers(new String[]{"ID", "Customer", "Email", "Product", "Qty", "Unit Price", "Total", "Date", "Status"});
        ordersTable = new JTable(ordersModel);
        AppTheme.styleTable(ordersTable);

        DefaultTableModel checkoutModel = new DefaultTableModel();
        checkoutModel.setColumnIdentifiers(new String[]{"Checkout ID", "Transaction ID", "Customer", "Email", "Recorded name", "Payment", "Checkout date"});
        checkoutTable = new JTable(checkoutModel);
        AppTheme.styleTable(checkoutTable);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(AppTheme.CONTENT_BG);
        tabs.setForeground(AppTheme.TEXT_PRIMARY);
        tabs.addTab("Orders by customer", new JScrollPane(ordersTable));
        tabs.addTab("Checkout records", new JScrollPane(checkoutTable));

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(AppTheme.CONTENT_BG);
        right.add(tabs, BorderLayout.CENTER);
        getContentPane().add(right, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 0, 730, 570));

        pack();
        setLocationRelativeTo(null);
    }

    private JButton addNav(String text) {
        return new JButton(text);
    }

    private void loadOrdersTab() {
        DefaultTableModel model = (DefaultTableModel) ordersTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT o.id, o.user_id, "
                    + "TRIM(COALESCE(r.f_name,'') || ' ' || COALESCE(r.l_name,'')) AS cust_name, "
                    + "COALESCE(r.email,'') AS email, o.product_name, o.quantity, o.unit_price, o.total, o.order_date, o.status "
                    + "FROM tbl_orders o "
                    + "LEFT JOIN tbl_register r ON o.user_id = r.r_id "
                    + "ORDER BY o.order_date DESC, o.id DESC";
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("cust_name");
                    if (name == null || name.trim().isEmpty()) {
                        name = "User ID " + rs.getInt("user_id");
                    }
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        name.trim(),
                        rs.getString("email") != null ? rs.getString("email") : "",
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("total"),
                        rs.getString("order_date"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadCheckoutTab() {
        DefaultTableModel model = (DefaultTableModel) checkoutTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT c.id, c.transaction_id, "
                    + "TRIM(COALESCE(r.f_name,'') || ' ' || COALESCE(r.l_name,'')) AS reg_name, "
                    + "COALESCE(r.email,'') AS email, c.customer_name AS recorded_name, c.payment_mode, c.checkout_date "
                    + "FROM tbl_checkout c "
                    + "LEFT JOIN tbl_register r ON c.user_id = r.r_id "
                    + "ORDER BY c.checkout_date DESC, c.id DESC";
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String regName = rs.getString("reg_name");
                    if (regName == null || regName.trim().isEmpty()) {
                        regName = rs.getString("recorded_name") != null ? rs.getString("recorded_name") : "";
                    }
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("transaction_id"),
                        regName != null ? regName.trim() : "",
                        rs.getString("email") != null ? rs.getString("email") : "",
                        rs.getString("recorded_name") != null ? rs.getString("recorded_name") : "",
                        rs.getString("payment_mode"),
                        rs.getString("checkout_date")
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
