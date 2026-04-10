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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Admin view of all orders (Urban Clothing).
 */
public class AdminOrders extends javax.swing.JFrame {

    private JPanel jPanel1;
    private JButton dashboardBtn;
    private JButton productsBtn;
    private JButton ordersBtn;
    private JButton ratingsBtn;
    private JButton customersBtn;
    private JButton manageBtn;
    private JButton logoutBtn;
    private JTable ordersTable;
    private javax.swing.JLabel jLabel2;

    public AdminOrders() {
        DatabaseSetup.ensureSchema();
        initComponents();
        AppTheme.styleSidebarPanel(jPanel1);
        AppTheme.styleTable(ordersTable);
        getContentPane().setBackground(AppTheme.CONTENT_BG);
        jLabel2.setFont(AppTheme.FONT_TITLE);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        ordersBtn.setBackground(AppTheme.ACCENT);
        loadOrders();
        AuthGuard.protectAdmin(this);
        setTitle("Urban Clothing - Orders (Admin)");
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().setBackground(AppTheme.CONTENT_BG);

        jPanel1 = new JPanel();
        jPanel1.setBackground(AppTheme.SIDEBAR_BG);
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2 = new javax.swing.JLabel();
        jLabel2.setFont(AppTheme.FONT_TITLE);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        jLabel2.setText("Orders");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 15, 200, 30));

        dashboardBtn = new JButton("Dashboard");
        productsBtn = new JButton("Products");
        ordersBtn = new JButton("Orders");
        ratingsBtn = new JButton("Ratings");
        customersBtn = new JButton("Customers");
        manageBtn = new JButton("Manage User");
        logoutBtn = new JButton("LOG OUT");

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

        dashboardBtn.addActionListener(e -> { new dashboard().setVisible(true); dispose(); });
        productsBtn.addActionListener(e -> { new products().setVisible(true); dispose(); });
        ordersBtn.addActionListener(e -> loadOrders());
        ratingsBtn.addActionListener(e -> { new AdminRatings().setVisible(true); dispose(); });
        customersBtn.addActionListener(e -> { new AdminCustomerActivity().setVisible(true); dispose(); });
        manageBtn.addActionListener(e -> { new manageuser().setVisible(true); dispose(); });
        logoutBtn.addActionListener(e -> doLogout());

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 250, 570));

        DefaultTableModel model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"ID", "Customer", "Email", "Product", "Qty", "Unit Price", "Total", "Date", "Status", "Arrival Date"});
        ordersTable = new JTable(model);
        ordersTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = ordersTable.getSelectedRow();
                if (row < 0) return;
                int orderId = (int) ordersTable.getValueAt(row, 0);
                String currentStatus = ordersTable.getValueAt(row, 8).toString();

                String date = JOptionPane.showInputDialog(AdminOrders.this, "Enter Arrival Date (e.g. April 15, 2024):", "Update Order Arrival", JOptionPane.QUESTION_MESSAGE);
                if (date == null) return;

                Object[] options = {"Pending", "Processing", "Completed", "Cancelled"};
                int choice = JOptionPane.showOptionDialog(AdminOrders.this, "Update status to:", "Status Update", 
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                
                if (choice < 0) return;
                String newStatus = options[choice].toString();

                try (Connection conn = DBConnection.connectDB()) {
                    String update = "UPDATE tbl_orders SET arrival_date = ?, status = ? WHERE id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(update)) {
                        ps.setString(1, date.trim());
                        ps.setString(2, newStatus);
                        ps.setInt(3, orderId);
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(AdminOrders.this, "Order updated successfully!");
                        loadOrders();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(AdminOrders.this, "Error: " + e.getMessage());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(ordersTable);
        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        JPanel right = new JPanel();
        right.setBackground(AppTheme.CONTENT_BG);
        right.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        right.add(scroll, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 16, 668, 528));
        getContentPane().add(right, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 0, 730, 570));

        pack();
        setLocationRelativeTo(null);
    }

    private void loadOrders() {
        DefaultTableModel model = (DefaultTableModel) ordersTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT o.id, o.user_id, "
                    + "TRIM(COALESCE(r.f_name,'') || ' ' || COALESCE(r.l_name,'')) AS cust_name, "
                    + "COALESCE(r.email,'') AS email, o.product_name, o.quantity, o.unit_price, o.total, o.order_date, o.status, o.arrival_date "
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
                        rs.getString("status"),
                        rs.getString("arrival_date") != null ? rs.getString("arrival_date") : ""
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
