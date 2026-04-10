package mysystem;

import config.AppTheme;
import config.AuthGuard;
import config.DBConnection;
import config.DatabaseSetup;
import config.UserSession;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * User: My Orders (Track Order) - Urban Clothing.
 */
public class trackorder extends javax.swing.JFrame {

    private Color defaultColor = AppTheme.NAV_BUTTON_BG;
    private Color activeColor  = AppTheme.ACCENT;
    private JTable ordersTable;
    private JTable productsTable;

    public trackorder() {
        initComponents();
        AppTheme.styleSidebarPanel(jPanel1);
        AppTheme.styleContentPanel(jPanel2);
        getContentPane().setBackground(AppTheme.CONTENT_BG);
        jPanel2.setBackground(AppTheme.CONTENT_BG);
        JButton[] navBtns = { trackorder, products, orders, ratings };
        for (JButton btn : navBtns) AppTheme.styleNavButton(btn, false);
        AppTheme.styleNavButton(logout, true);
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        AuthGuard.protectUser(this);
        setTitle("Urban Clothing - My Orders");
        DatabaseSetup.ensureSchema();

        DefaultTableModel orderModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        orderModel.setColumnIdentifiers(new String[]{"Order ID", "Product ID", "Product", "Qty", "Unit Price", "Total", "Date", "Status", "Grp", "Arrival Date"});
        ordersTable = new JTable(orderModel);
        AppTheme.styleTable(ordersTable);
        if (ordersTable.getColumnModel().getColumnCount() > 1) {
            ordersTable.getColumnModel().getColumn(1).setMinWidth(0);
            ordersTable.getColumnModel().getColumn(1).setMaxWidth(0);
            ordersTable.getColumnModel().getColumn(1).setWidth(0);
        }
        int grpCol = 8;
        if (ordersTable.getColumnModel().getColumnCount() > grpCol) {
            ordersTable.getColumnModel().getColumn(grpCol).setMinWidth(0);
            ordersTable.getColumnModel().getColumn(grpCol).setMaxWidth(0);
            ordersTable.getColumnModel().getColumn(grpCol).setWidth(0);
        }

        DefaultTableModel prodModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        prodModel.setColumnIdentifiers(new String[]{"Product", "Description", "Price", "Stock", "Category"});
        productsTable = new JTable(prodModel);
        AppTheme.styleTable(productsTable);

        jPanel2.removeAll();
        jPanel2.setLayout(new BorderLayout(8, 8));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        jPanel2.setBackground(AppTheme.CONTENT_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.CONTENT_BG);
        header.add(jLabel9, BorderLayout.EAST);

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(AppTheme.CONTENT_BG);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        topBar.setBackground(AppTheme.CONTENT_BG);
        JLabel lblProdHint = new JLabel("Products — select and create order:");
        lblProdHint.setFont(AppTheme.FONT_HEADING);
        lblProdHint.setForeground(AppTheme.TEXT_PRIMARY);
        JButton btnOrderNow = new JButton("Order Now");
        AppTheme.stylePrimaryButton(btnOrderNow);
        btnOrderNow.addActionListener(e -> {
            new customertransaction().setVisible(true);
            this.dispose();
        });
        topBar.add(lblProdHint);
        topBar.add(Box.createHorizontalStrut(8));
        topBar.add(btnOrderNow);
        topSection.add(topBar);

        JLabel lblAvail = new JLabel("Available Products");
        lblAvail.setFont(AppTheme.FONT_HEADING);
        lblAvail.setForeground(AppTheme.TEXT_SECONDARY);
        lblAvail.setAlignmentX(0f);
        lblAvail.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
        topSection.add(lblAvail);

        JScrollPane spProd = new JScrollPane(productsTable);
        spProd.setPreferredSize(new Dimension(680, 160));
        topSection.add(spProd);

        JPanel bottomSection = new JPanel();
        bottomSection.setLayout(new BoxLayout(bottomSection, BoxLayout.Y_AXIS));
        bottomSection.setBackground(AppTheme.CONTENT_BG);

        JLabel lblMy = new JLabel("My Orders");
        lblMy.setFont(AppTheme.FONT_HEADING);
        lblMy.setForeground(AppTheme.TEXT_SECONDARY);
        lblMy.setAlignmentX(0f);
        lblMy.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
        bottomSection.add(lblMy);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        actionRow.setBackground(AppTheme.CONTENT_BG);
        JButton btnCheckoutNav = new JButton("Checkout");
        JButton btnRate = new JButton("Rate product");
        JButton btnViewChk = new JButton("View Checkout Details");
        AppTheme.styleSecondaryButton(btnCheckoutNav);
        AppTheme.styleSecondaryButton(btnRate);
        AppTheme.styleSecondaryButton(btnViewChk);
        btnCheckoutNav.addActionListener(e -> {
            new customertransaction().setVisible(true);
            this.dispose();
        });
        btnRate.addActionListener(e -> rateSelectedOrder());
        btnViewChk.addActionListener(e -> viewCheckoutDetails());
        actionRow.add(btnCheckoutNav);
        actionRow.add(btnRate);
        actionRow.add(btnViewChk);
        bottomSection.add(actionRow);

        JScrollPane spOrd = new JScrollPane(ordersTable);
        spOrd.setPreferredSize(new Dimension(680, 200));
        bottomSection.add(spOrd);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSection, bottomSection);
        split.setResizeWeight(0.42);
        split.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.TABLE_GRID));
        split.setBackground(AppTheme.CONTENT_BG);

        jPanel2.add(header, BorderLayout.NORTH);
        jPanel2.add(split, BorderLayout.CENTER);
        jPanel2.revalidate();
        jPanel2.repaint();
        loadProductsCatalog();
        loadMyOrders();
        resetMenuColors();
        orders.setBackground(activeColor);
    }

    private void loadProductsCatalog() {
        DefaultTableModel model = (DefaultTableModel) productsTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT name, description, price, quantity, category FROM tbl_products WHERE quantity > 0";
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getString("category")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadMyOrders() {
        DefaultTableModel model = (DefaultTableModel) ordersTable.getModel();
        model.setRowCount(0);
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String sql = "SELECT id, product_id, product_name, quantity, unit_price, total, order_date, status, IFNULL(order_group_id, 0) AS order_group_id, arrival_date FROM tbl_orders WHERE user_id = ? ORDER BY order_date DESC, id DESC";
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, UserSession.id);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price"),
                            rs.getDouble("total"),
                            rs.getString("order_date"),
                            rs.getString("status"),
                            rs.getLong("order_group_id"),
                            rs.getString("arrival_date") != null ? rs.getString("arrival_date") : ""
                        });
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void rateSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order line first.");
            return;
        }
        DefaultTableModel m = (DefaultTableModel) ordersTable.getModel();
        int orderId = Integer.parseInt(m.getValueAt(row, 0).toString());
        int productId = Integer.parseInt(m.getValueAt(row, 1).toString());
        String productName = m.getValueAt(row, 2).toString();
        String s = JOptionPane.showInputDialog(this, "Rate 1–5 for \"" + productName + "\":", "5");
        if (s == null) {
            return;
        }
        int r;
        try {
            r = Integer.parseInt(s.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a number from 1 to 5.");
            return;
        }
        if (r < 1 || r > 5) {
            JOptionPane.showMessageDialog(this, "Rating must be between 1 and 5.");
            return;
        }
        String review = JOptionPane.showInputDialog(this, "Short review (optional):");
        String when = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                return;
            }
            String ins = "INSERT INTO tbl_ratings (order_id, user_id, product_id, product_name, rating, created_at, review) VALUES (?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(ins)) {
                ps.setInt(1, orderId);
                ps.setInt(2, UserSession.id);
                ps.setInt(3, productId);
                ps.setString(4, productName);
                ps.setInt(5, r);
                ps.setString(6, when);
                ps.setString(7, review != null ? review : "");
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Thank you for your rating.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void viewCheckoutDetails() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order line first.");
            return;
        }
        DefaultTableModel m = (DefaultTableModel) ordersTable.getModel();
        int orderId = Integer.parseInt(m.getValueAt(row, 0).toString());
        long orderGroupId = 0L;
        Object grpObj = m.getValueAt(row, 8);
        if (grpObj != null) {
            try {
                orderGroupId = Long.parseLong(grpObj.toString().trim());
            } catch (NumberFormatException ignored) { }
        }

        NumberFormat money = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));

        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }
            if (orderGroupId > 0) {
                StringBuilder receipt = buildGroupReceipt(conn, orderGroupId, money);
                if (receipt != null) {
                    customertransaction.showReceiptDialog(this, receipt.toString(), "Receipt - Your order");
                    return;
                }
            }
            singleLineReceiptFallback(orderId, m, row, money, conn);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /**
     * Full receipt for one checkout (all cart lines share order_group_id).
     */
    private StringBuilder buildGroupReceipt(Connection conn, long orderGroupId, NumberFormat money) throws Exception {
        String chkSql = "SELECT c.transaction_id, c.customer_name, c.payment_mode, c.checkout_date "
            + "FROM tbl_checkout c INNER JOIN tbl_orders o ON c.order_id = o.id "
            + "WHERE o.user_id = ? AND o.order_group_id = ? LIMIT 1";
        String transId = null;
        String custName = "";
        String payMode = "Cash";
        String chkDate = "";
        try (PreparedStatement ps = conn.prepareStatement(chkSql)) {
            ps.setInt(1, UserSession.id);
            ps.setLong(2, orderGroupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    transId = rs.getString("transaction_id");
                    custName = rs.getString("customer_name");
                    payMode = rs.getString("payment_mode") != null ? rs.getString("payment_mode") : "Cash";
                    chkDate = rs.getString("checkout_date");
                }
            }
        }

        String linesSql = "SELECT id, product_id, product_name, quantity, unit_price, total, order_date, status "
            + "FROM tbl_orders WHERE user_id = ? AND order_group_id = ? ORDER BY id";

        StringBuilder receipt = new StringBuilder();
        receipt.append("==============================================\n");
        receipt.append("            URBAN CLOTHING\n");
        receipt.append("            ORDER RECEIPT\n");
        receipt.append("==============================================\n");
        if (transId != null) {
            receipt.append("Transaction   ").append(transId).append('\n');
            receipt.append("Checked out   ").append(chkDate != null ? chkDate : "").append('\n');
            receipt.append("Customer      ").append(custName != null && !custName.trim().isEmpty() ? custName.trim() : "(on file)").append('\n');
        } else {
            receipt.append("Transaction   (not on file - older purchase)\n");
            String who = ((UserSession.fname != null ? UserSession.fname : "") + " " + (UserSession.lname != null ? UserSession.lname : "")).trim();
            receipt.append("Customer      ").append(who.isEmpty() ? "(on file)" : who).append('\n');
        }
        receipt.append("Order group   ").append(orderGroupId).append('\n');
        if (UserSession.email != null && !UserSession.email.isEmpty()) {
            receipt.append("Email         ").append(UserSession.email).append('\n');
        }
        receipt.append("Customer ID   ").append(UserSession.id).append('\n');
        receipt.append("----------------------------------------------\n");
        receipt.append("ITEMS\n");
        receipt.append("----------------------------------------------\n");

        double sum = 0;
        int lineCount = 0;
        try (PreparedStatement ps = conn.prepareStatement(linesSql)) {
            ps.setInt(1, UserSession.id);
            ps.setLong(2, orderGroupId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lineCount++;
                    String pName = rs.getString("product_name");
                    int qty = rs.getInt("quantity");
                    double unit = rs.getDouble("unit_price");
                    double line = rs.getDouble("total");
                    int pid = rs.getInt("product_id");
                    int oid = rs.getInt("id");
                    sum += line;
                    receipt.append(pName).append('\n');
                    receipt.append(String.format(Locale.US, "  Line #%d  Product #%d  |  Qty %d  x  %s  =  %s%n",
                        oid, pid, qty, money.format(unit), money.format(line)));
                }
            }
        }
        if (lineCount == 0) {
            return null;
        }

        receipt.append("----------------------------------------------\n");
        receipt.append(String.format(Locale.US, "%-20s %24s%n", "TOTAL", money.format(sum)));
        receipt.append("----------------------------------------------\n");
        if (transId != null) {
            receipt.append("Payment: ").append(payMode).append('\n');
        } else {
            receipt.append("Payment: (checkout metadata not stored for this order)\n");
        }
        receipt.append("==============================================\n");
        receipt.append("Thank you for shopping at Urban Clothing!\n");
        receipt.append("==============================================\n");
        return receipt;
    }

    private void singleLineReceiptFallback(int orderId, DefaultTableModel m, int row, NumberFormat money, Connection conn)
        throws Exception {
        String productName = m.getValueAt(row, 2).toString();
        int qty = Integer.parseInt(m.getValueAt(row, 3).toString());
        double unit = Double.parseDouble(m.getValueAt(row, 4).toString());
        double total = Double.parseDouble(m.getValueAt(row, 5).toString());
        String date = m.getValueAt(row, 6).toString();
        String status = m.getValueAt(row, 7).toString();

        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("            URBAN CLOTHING\n");
        sb.append("         ORDER LINE DETAIL\n");
        sb.append("==============================================\n");
        sb.append("Order line #").append(orderId).append('\n');
        sb.append("Date / time  ").append(date).append('\n');
        sb.append("Status       ").append(status).append("\n\n");
        sb.append(productName).append('\n');
        sb.append(String.format(Locale.US, "  Qty %d  x  %s  =  %s%n", qty, money.format(unit), money.format(total)));

        String sql = "SELECT transaction_id, customer_name, payment_mode, checkout_date, phone_number, address "
            + "FROM tbl_checkout WHERE user_id = ? AND order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.id);
            ps.setInt(2, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sb.append("\n----------------------------------------------\n");
                    sb.append("CHECKOUT\n");
                    sb.append("----------------------------------------------\n");
                    sb.append("Transaction  ").append(rs.getString("transaction_id")).append('\n');
                    sb.append("Customer     ").append(rs.getString("customer_name")).append('\n');
                    sb.append("Payment      ").append(rs.getString("payment_mode")).append('\n');
                    sb.append("Checkout at  ").append(rs.getString("checkout_date")).append('\n');
                    String phone = rs.getString("phone_number");
                    if (phone != null && !phone.isEmpty()) {
                        sb.append("Phone        ").append(phone).append('\n');
                    }
                    String addr = rs.getString("address");
                    if (addr != null && !addr.isEmpty()) {
                        sb.append("Address      ").append(addr).append('\n');
                    }
                } else {
                    sb.append("\n----------------------------------------------\n");
                    sb.append("No checkout row is stored for this line.\n");
                    sb.append("Older orders may lack receipt data.\n");
                    sb.append("New purchases show a full receipt here.\n");
                }
            }
        }
        sb.append("==============================================\n");
        customertransaction.showReceiptDialog(this, sb.toString(), "Receipt - Order details");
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
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(153, 153, 255));

        jLabel2.setFont(new java.awt.Font("Century Gothic", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(240, 240, 240));
        jLabel2.setText("Orders");

        products.setBackground(new java.awt.Color(102, 102, 102));
        products.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        products.setText("Products");
        products.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        products.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                productsMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                productsMouseEntered(evt);
            }
        });
        products.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                productsActionPerformed(evt);
            }
        });

        orders.setBackground(new java.awt.Color(102, 102, 102));
        orders.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        orders.setText("Orders");
        orders.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        orders.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ordersMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ordersMouseEntered(evt);
            }
        });
        orders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ordersActionPerformed(evt);
            }
        });

        ratings.setBackground(new java.awt.Color(102, 102, 102));
        ratings.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        ratings.setText("Ratings");
        ratings.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        ratings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ratingsMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ratingsMouseEntered(evt);
            }
        });
        ratings.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ratingsActionPerformed(evt);
            }
        });

        logout.setBackground(new java.awt.Color(102, 102, 102));
        logout.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        logout.setText("LOG OUT");
        logout.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        logout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                logoutMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutMouseEntered(evt);
            }
        });
        logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutActionPerformed(evt);
            }
        });

        trackorder.setBackground(new java.awt.Color(102, 102, 102));
        trackorder.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        trackorder.setText("User Profile");
        trackorder.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        trackorder.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                trackorderMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                trackorderMouseEntered(evt);
            }
        });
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
                    .addComponent(trackorder, javax.swing.GroupLayout.DEFAULT_SIZE, 139, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(ratings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(orders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(products, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)))
                .addContainerGap(70, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(57, 57, 57)
                .addComponent(trackorder, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(products, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ratings, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addComponent(logout, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 270, 570));

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logosmall.png"))); // NOI18N
        jLabel9.setText("jLabel2");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 530, Short.MAX_VALUE)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel9)
                .addGap(0, 480, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 0, 710, 570));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void ratingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ratingsMouseClicked
        resetMenuColors();
        ratings.setBackground(activeColor);
    }//GEN-LAST:event_ratingsMouseClicked

    private void ratingsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ratingsMouseEntered
        resetMenuColors();
        ratings.setBackground(activeColor);
    }//GEN-LAST:event_ratingsMouseEntered

    private void ratingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ratingsActionPerformed
        new userratings().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_ratingsActionPerformed

    private void productsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_productsMouseClicked
        resetMenuColors();
        products.setBackground(activeColor);
    }//GEN-LAST:event_productsMouseClicked

    private void productsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_productsMouseEntered
        resetMenuColors();
        products.setBackground(activeColor);
    }//GEN-LAST:event_productsMouseEntered

    private void productsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_productsActionPerformed
        new customertransaction().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_productsActionPerformed

    private void ordersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ordersMouseClicked
        resetMenuColors();
        orders.setBackground(activeColor);
    }//GEN-LAST:event_ordersMouseClicked

    private void ordersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ordersMouseEntered
        resetMenuColors();
        orders.setBackground(activeColor);
    }//GEN-LAST:event_ordersMouseEntered

    private void ordersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ordersActionPerformed
        loadMyOrders();
        loadProductsCatalog();
    }//GEN-LAST:event_ordersActionPerformed

    private void logoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseClicked
        resetMenuColors();
        logout.setBackground(activeColor);
    }//GEN-LAST:event_logoutMouseClicked

    private void logoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoutMouseEntered
        resetMenuColors();
        logout.setBackground(activeColor);
    }//GEN-LAST:event_logoutMouseEntered

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutActionPerformed
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            UserSession.clear();
            new login().setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_logoutActionPerformed

    private void trackorderMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_trackorderMouseClicked
        resetMenuColors();
        trackorder.setBackground(activeColor);
    }//GEN-LAST:event_trackorderMouseClicked

    private void trackorderMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_trackorderMouseEntered
        resetMenuColors();
        trackorder.setBackground(activeColor);
    }//GEN-LAST:event_trackorderMouseEntered

    private void trackorderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_trackorderActionPerformed
        userprofile to = new userprofile();
        to.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_trackorderActionPerformed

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
            java.util.logging.Logger.getLogger(trackorder.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(trackorder.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(trackorder.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(trackorder.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new trackorder().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton logout;
    private javax.swing.JButton orders;
    private javax.swing.JButton products;
    private javax.swing.JButton ratings;
    private javax.swing.JButton trackorder;
    // End of variables declaration//GEN-END:variables
}
