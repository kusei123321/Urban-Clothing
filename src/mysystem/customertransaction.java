/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mysystem;

import config.AppTheme;
import config.DBConnection;
import config.AuthGuard;
import config.DatabaseSetup;
import config.UserSession;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author K
 */
public class customertransaction extends javax.swing.JFrame {
    
    int selectedProductId;

    Color defaultColor = AppTheme.NAV_BUTTON_BG;
    Color activeColor  = AppTheme.ACCENT;

    private JPanel rightCardHost;
    private JPanel browseCard;
    private JPanel shopCard;
    private CardLayout rightCards;
    private JPanel shopScrollHost;
    private javax.swing.JButton btnOrderNow;
    private javax.swing.JButton btnBackToBrowse;

    public customertransaction() {
        initComponents();
        AppTheme.styleSidebarPanel(jPanel1);
        AppTheme.styleContentPanel(jPanel3);
        getContentPane().setBackground(AppTheme.CONTENT_BG);
        jPanel3.setBackground(AppTheme.CONTENT_BG);
        AppTheme.styleTable(tblProducts);
        AppTheme.styleTable(tblCart);
        AppTheme.stylePrimaryButton(btnAddToCart);
        AppTheme.stylePrimaryButton(btnCheckout);
        txtCash.setToolTipText("Enter cash amount");
        jLabel2.setForeground(AppTheme.SIDEBAR_TEXT);
        JButton[] navBtns = { trackorder, products, orders, ratings };
        for (JButton btn : navBtns) AppTheme.styleNavButton(btn, false);
        AppTheme.styleNavButton(logout, true);
        lblTotal.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel7.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel3.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel8.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel6.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel5.setForeground(AppTheme.TEXT_PRIMARY);
        jLabel4.setForeground(AppTheme.TEXT_PRIMARY);
        AuthGuard.protect(this);
        if (config.AuthGuard.isAdmin()) {
            trackorder.setText("Dashboard");
        }
        setTitle("Urban Clothing - Shop");
        DatabaseSetup.ensureSchema();
        buildProductBrowseLayout();
        loadProducts();
        setupCartTable();
    }

    private void resetMenuColors() {
        JButton[] buttons = { trackorder, products, orders, ratings, logout };
        for (JButton btn : buttons)
            AppTheme.styleNavButtonDefaults(btn, btn == logout);
    }
    
    public void setupCartTable() {
        DefaultTableModel cartModel = new DefaultTableModel();
        cartModel.setColumnIdentifiers(new String[]{"Product ID", "Product Name", "Price", "Qty", "Total"});
        tblCart.setModel(cartModel);
    }

    public void loadProducts() {
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) return;
            String sql = "SELECT id, name, description, price, quantity, category FROM tbl_products WHERE quantity > 0";
            DefaultTableModel model = new DefaultTableModel();
            model.setColumnIdentifiers(new String[]{"ID", "Product Name", "Description", "Price", "Quantity", "Category"});
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getString("category")
                    });
                }
            }
            tblProducts.setModel(model);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    
    public void computeTotal(){
        double total = getCartTotalFromModel();
        lblTotal.setText(String.valueOf(total));
        if (txtTotal != null) {
            txtTotal.setText(lblTotal.getText());
        }
    }

    /** Sum line totals from cart — source of truth for checkout (not label text). */
    private double getCartTotalFromModel() {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object v = model.getValueAt(i, 4);
            if (v == null) continue;
            try {
                total += Double.parseDouble(v.toString().trim());
            } catch (NumberFormatException ignored) {}
        }
        return total;
    }

    private static int resolveInsertedRowId(Connection conn, PreparedStatement ps) throws SQLException {
        int id = -1;
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                id = rs.getInt(1);
            }
        }
        if ( id <= 0) {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    id = rs.getInt(1);
                }
            }
        }
        return id;
    }

    /**
     * Scrollable receipt with a stable size (plain JOptionPane + JTextArea is often clipped on Windows).
     */
    public static void showReceiptDialog(java.awt.Component parent, String receiptText, String title) {
        JTextArea area = new JTextArea(receiptText);
        area.setEditable(false);
        area.setOpaque(true);
        area.setBackground(new Color(0xFA, 0xFA, 0xFA));
        area.setForeground(new Color(0x20, 0x20, 0x20));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(14, 16, 14, 16));
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 440));
        scroll.setMinimumSize(new Dimension(360, 280));
        JOptionPane.showMessageDialog(parent, scroll, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private static String money(double v) {
        return NumberFormat.getCurrencyInstance(new Locale("en", "PH")).format(v);
    }

    private void buildProductBrowseLayout() {
        getContentPane().remove(jScrollPane1);
        getContentPane().remove(jPanel3);
        getContentPane().remove(lblTotal);
        getContentPane().remove(jLabel7);
        getContentPane().remove(txtProduct);
        getContentPane().remove(txtPrice);
        getContentPane().remove(jLabel3);
        getContentPane().remove(jLabel8);

        rightCards = new CardLayout();
        rightCardHost = new JPanel(rightCards);
        rightCardHost.setBackground(AppTheme.CONTENT_BG);

        browseCard = new JPanel(new BorderLayout(0, 12));
        browseCard.setBackground(AppTheme.CONTENT_BG);
        browseCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        topBar.setBackground(AppTheme.CONTENT_BG);
        javax.swing.JLabel lblBrowseTitle = new javax.swing.JLabel("Products");
        lblBrowseTitle.setFont(AppTheme.FONT_TITLE);
        lblBrowseTitle.setForeground(AppTheme.TEXT_PRIMARY);
        btnOrderNow = new javax.swing.JButton("Order Now");
        AppTheme.stylePrimaryButton(btnOrderNow);
        btnOrderNow.addActionListener(e -> showShopCard());
        topBar.add(lblBrowseTitle);
        topBar.add(btnOrderNow);

        browseCard.add(topBar, BorderLayout.NORTH);
        jScrollPane1.setPreferredSize(new Dimension(680, 480));
        browseCard.add(jScrollPane1, BorderLayout.CENTER);

        shopCard = new JPanel(new BorderLayout(0, 8));
        shopCard.setBackground(AppTheme.CONTENT_BG);
        shopCard.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        JPanel northShop = new JPanel(new BorderLayout(8, 0));
        northShop.setBackground(AppTheme.CONTENT_BG);
        btnBackToBrowse = new javax.swing.JButton("Back to catalog");
        AppTheme.styleSecondaryButton(btnBackToBrowse);
        btnBackToBrowse.addActionListener(e -> showBrowseCard());
        northShop.add(btnBackToBrowse, BorderLayout.WEST);
        shopScrollHost = new JPanel(new BorderLayout());
        shopScrollHost.setBackground(AppTheme.CONTENT_BG);
        northShop.add(shopScrollHost, BorderLayout.CENTER);

        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        fieldsRow.setBackground(AppTheme.CONTENT_BG);
        fieldsRow.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.TABLE_GRID));
        javax.swing.JLabel lblSumHint = new javax.swing.JLabel("Cart total:");
        lblSumHint.setForeground(AppTheme.TEXT_SECONDARY);
        fieldsRow.add(jLabel8);
        fieldsRow.add(txtProduct);
        fieldsRow.add(jLabel3);
        fieldsRow.add(txtPrice);
        fieldsRow.add(jLabel4);
        fieldsRow.add(txtQty);
        fieldsRow.add(lblSumHint);
        fieldsRow.add(lblTotal);

        JPanel mid = new JPanel(new BorderLayout(0, 6));
        mid.setBackground(AppTheme.CONTENT_BG);
        mid.add(northShop, BorderLayout.NORTH);
        mid.add(fieldsRow, BorderLayout.CENTER);

        shopCard.add(mid, BorderLayout.NORTH);
        shopCard.add(jPanel3, BorderLayout.CENTER);

        rightCardHost.add(browseCard, "BROWSE");
        rightCardHost.add(shopCard, "SHOP");

        getContentPane().add(rightCardHost, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 0, 710, 570));
        showBrowseCard();
        products.setBackground(activeColor);
    }

    private void showBrowseCard() {
        if (shopScrollHost != null) {
            shopScrollHost.removeAll();
        }
        if (browseCard != null && jScrollPane1.getParent() != browseCard) {
            if (jScrollPane1.getParent() != null) {
                ((java.awt.Container) jScrollPane1.getParent()).remove(jScrollPane1);
            }
            jScrollPane1.setPreferredSize(new Dimension(680, 480));
            browseCard.add(jScrollPane1, BorderLayout.CENTER);
            browseCard.revalidate();
            browseCard.repaint();
        }
        if (rightCards != null && rightCardHost != null) {
            rightCards.show(rightCardHost, "BROWSE");
        }
    }

    private void showShopCard() {
        if (browseCard != null && jScrollPane1.getParent() == browseCard) {
            browseCard.remove(jScrollPane1);
            browseCard.revalidate();
        }
        if (shopScrollHost != null) {
            shopScrollHost.removeAll();
            jScrollPane1.setPreferredSize(new Dimension(660, 120));
            shopScrollHost.add(jScrollPane1, BorderLayout.CENTER);
            shopScrollHost.revalidate();
        }
        if (rightCards != null && rightCardHost != null) {
            rightCards.show(rightCardHost, "SHOP");
        }
        shopCard.revalidate();
        shopCard.repaint();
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        lblTotal = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtProduct = new javax.swing.JTextField();
        txtPrice = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        txtChange = new javax.swing.JTextField();
        txtTotal = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtQty = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        btnAddToCart = new javax.swing.JButton();
        btnCheckout = new javax.swing.JButton();
        txtCash = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(153, 153, 255));

        jLabel2.setFont(new java.awt.Font("Century Gothic", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(240, 240, 240));
        jLabel2.setText("Products");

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
                    .addComponent(logout, javax.swing.GroupLayout.DEFAULT_SIZE, 139, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(ratings, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(orders, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(products, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(trackorder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)))
                .addContainerGap(70, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(57, 57, 57)
                .addComponent(trackorder, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(products, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(orders, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ratings, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(logout, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(48, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 270, 570));

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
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
        tblProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblProductsMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblProducts);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 50, 690, 110));

        lblTotal.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(240, 240, 240));
        lblTotal.setText("0");
        getContentPane().add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 320, 50, 20));

        jLabel7.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(240, 240, 240));
        jLabel7.setText("Cash");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 320, 70, 20));
        getContentPane().add(txtProduct, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 500, 90, 30));

        txtPrice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPriceActionPerformed(evt);
            }
        });
        getContentPane().add(txtPrice, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 500, 90, 30));

        jLabel3.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(240, 240, 240));
        jLabel3.setText("Price");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 470, 70, 20));

        jLabel8.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(240, 240, 240));
        jLabel8.setText("Product");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 470, 70, 20));

        jPanel3.setBackground(new java.awt.Color(0, 0, 0));

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logosmall.png"))); // NOI18N
        jLabel10.setText("jLabel2");

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblCart);

        txtChange.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtChangeActionPerformed(evt);
            }
        });

        txtTotal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(240, 240, 240));
        jLabel6.setText("Total");

        jLabel5.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(240, 240, 240));
        jLabel5.setText("Change");

        txtQty.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtQtyActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(240, 240, 240));
        jLabel4.setText("Quantity");

        btnAddToCart.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btnAddToCart.setText("ADD TO CART");
        btnAddToCart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddToCartActionPerformed(evt);
            }
        });

        btnCheckout.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btnCheckout.setText("CHECKOUT");
        btnCheckout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckoutActionPerformed(evt);
            }
        });

        cmbPaymentMode = new javax.swing.JComboBox<>(new String[]{"Cash", "GCash", "Bank Transfer"});
        cmbPaymentMode.setFont(new java.awt.Font("Century Gothic", 1, 14));

        txtCash.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCashActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 690, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtChange, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(133, 133, 133)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCash, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(btnAddToCart)
                        .addGap(18, 18, 18)
                        .addComponent(cmbPaymentMode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnCheckout)
                        .addGap(22, 22, 22))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel10)
                .addGap(114, 114, 114)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddToCart, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbPaymentMode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCheckout, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCash, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtChange, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36))
        );

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 0, 710, 570));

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
        resetMenuColors();
        products.setBackground(activeColor);
        showBrowseCard();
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
        new trackorder().setVisible(true);
        this.dispose();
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
        if (config.AuthGuard.isAdmin()) {
            new dashboard().setVisible(true);
        } else {
            new userprofile().setVisible(true);
        }
        this.dispose();
    }//GEN-LAST:event_trackorderActionPerformed

    private void tblProductsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblProductsMouseClicked
        int row = tblProducts.getSelectedRow();
        if (row < 0) return;
        selectedProductId = Integer.parseInt(tblProducts.getValueAt(row, 0).toString());
        txtProduct.setText(tblProducts.getValueAt(row, 1).toString());
        txtPrice.setText(tblProducts.getValueAt(row, 3).toString());
    }//GEN-LAST:event_tblProductsMouseClicked

    private void txtQtyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtQtyActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtQtyActionPerformed

    private void txtChangeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtChangeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtChangeActionPerformed

    private void txtCashActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCashActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCashActionPerformed

    private void txtTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalActionPerformed

    private void btnAddToCartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddToCartActionPerformed
        int row = tblProducts.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }
        String qtyStr = txtQty.getText().trim();
        if (qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter quantity.");
            return;
        }
        int productId = Integer.parseInt(tblProducts.getValueAt(row, 0).toString());
        String name = tblProducts.getValueAt(row, 1).toString();
        double price = Double.parseDouble(tblProducts.getValueAt(row, 3).toString());
        int available = Integer.parseInt(tblProducts.getValueAt(row, 4).toString());
        int qty = Integer.parseInt(qtyStr);
        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be at least 1.");
            return;
        }
        if (qty > available) {
            JOptionPane.showMessageDialog(this, "Not enough stock! Available: " + available);
            return;
        }
        double total = price * qty;
        ((DefaultTableModel) tblCart.getModel()).addRow(new Object[]{productId, name, price, qty, total});
        computeTotal();
    }//GEN-LAST:event_btnAddToCartActionPerformed

    private void btnCheckoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckoutActionPerformed
        DefaultTableModel cartModel = (DefaultTableModel) tblCart.getModel();
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }
        computeTotal();
        double totalSale = getCartTotalFromModel();
        if (totalSale <= 0) {
            JOptionPane.showMessageDialog(this, "Invalid total.");
            return;
        }
        double cash;
        String cashStr = txtCash.getText().trim();
        if (cashStr.isEmpty()) {
            cashStr = JOptionPane.showInputDialog(this, "Enter cash amount:", "Cash", JOptionPane.QUESTION_MESSAGE);
            if (cashStr == null || cashStr.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cash amount is required.");
                return;
            }
            cashStr = cashStr.trim();
            txtCash.setText(cashStr);
        }
        try {
            cash = Double.parseDouble(cashStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for cash.");
            txtCash.requestFocus();
            return;
        }
        if (cash < totalSale) {
            JOptionPane.showMessageDialog(this, "Insufficient cash!");
            return;
        }
        double change = cash - totalSale;
        if (txtChange != null) txtChange.setText(String.valueOf(change));

        String paymentMode = cmbPaymentMode.getSelectedItem().toString();

        Connection conn = DBConnection.connectDB();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }
        String orderDate = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String receiptDate = new java.text.SimpleDateFormat("MMMM d, yyyy  h:mm a", Locale.US).format(new java.util.Date());
        long orderGroupId = System.currentTimeMillis();
        String transId = "T" + orderGroupId;
        String custName = (UserSession.fname != null ? UserSession.fname : "") + " " + (UserSession.lname != null ? UserSession.lname : "");
        StringBuilder receipt = new StringBuilder();
        receipt.append("==============================================\n");
        receipt.append("            URBAN CLOTHING\n");
        receipt.append("               RECEIPT\n");
        receipt.append("==============================================\n");
        receipt.append("Transaction   ").append(transId).append('\n');
        receipt.append("Store time    ").append(orderDate).append('\n');
        receipt.append("Printed       ").append(receiptDate).append('\n');
        if (UserSession.username != null && !UserSession.username.trim().isEmpty()) {
            receipt.append("Username      ").append(UserSession.username.trim()).append('\n');
        }
        receipt.append("Customer      ").append(custName.trim().isEmpty() ? "(guest)" : custName.trim()).append('\n');
        if (UserSession.email != null && !UserSession.email.isEmpty()) {
            receipt.append("Email         ").append(UserSession.email).append('\n');
        }
        receipt.append("Customer ID   ").append(UserSession.id).append('\n');
        receipt.append("----------------------------------------------\n");
        receipt.append("ITEMS\n");
        receipt.append("----------------------------------------------\n");

        List<Integer> orderLineIds = new ArrayList<>();

        try {
            conn.setAutoCommit(false);
            String ins = "INSERT INTO tbl_orders (user_id, product_id, product_name, quantity, unit_price, total, order_date, status, order_group_id) VALUES (?,?,?,?,?,?,?,'Pending',?)";

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int productId = Integer.parseInt(cartModel.getValueAt(i, 0).toString());
                String productName = cartModel.getValueAt(i, 1).toString();
                double unitPrice = Double.parseDouble(cartModel.getValueAt(i, 2).toString());
                int qty = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                double lineTotal = Double.parseDouble(cartModel.getValueAt(i, 4).toString());

                receipt.append(productName).append('\n');
                receipt.append(String.format(Locale.US, "  Product #%d  |  Qty %d  x  %s  =  %s\n",
                    productId, qty, money(unitPrice), money(lineTotal)));

                int orderLineId = -1;
                try (PreparedStatement ps = conn.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, UserSession.id);
                    ps.setInt(2, productId);
                    ps.setString(3, productName);
                    ps.setInt(4, qty);
                    ps.setDouble(5, unitPrice);
                    ps.setDouble(6, lineTotal);
                    ps.setString(7, orderDate);
                    ps.setLong(8, orderGroupId);
                    ps.executeUpdate();
                    orderLineId = resolveInsertedRowId(conn, ps);
                }
                if (orderLineId > 0) {
                    orderLineIds.add(orderLineId);
                }

                try (PreparedStatement up = conn.prepareStatement("UPDATE tbl_products SET quantity = quantity - ? WHERE id = ?")) {
                    up.setInt(1, qty);
                    up.setInt(2, productId);
                    up.executeUpdate();
                }

                if (orderLineId > 0) {
                    String chk = "INSERT INTO tbl_checkout (order_id, user_id, transaction_id, customer_name, checkout_date, payment_mode) VALUES (?,?,?,?,?,?)";
                    try (PreparedStatement ps = conn.prepareStatement(chk)) {
                        ps.setInt(1, orderLineId);
                        ps.setInt(2, UserSession.id);
                        ps.setString(3, transId);
                        ps.setString(4, custName.trim());
                        ps.setString(5, orderDate);
                        ps.setString(6, paymentMode);
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            receipt.append("----------------------------------------------\n");
            receipt.append(String.format(Locale.US, "%-20s %24s%n", "SUBTOTAL", money(totalSale)));
            receipt.append(String.format(Locale.US, "%-20s %24s%n", "TOTAL DUE", money(totalSale)));
            receipt.append(String.format(Locale.US, "%-20s %24s%n", "CASH TENDERED", money(cash)));
            receipt.append(String.format(Locale.US, "%-20s %24s%n", "CHANGE", money(change)));
            receipt.append("----------------------------------------------\n");
            receipt.append("Payment method: ").append(paymentMode).append("\n");
            receipt.append("Order group ID: ").append(orderGroupId).append('\n');
            if (!orderLineIds.isEmpty()) {
                receipt.append("Order line IDs: ");
                for (int j = 0; j < orderLineIds.size(); j++) {
                    if (j > 0) receipt.append(", ");
                    receipt.append(orderLineIds.get(j));
                }
                receipt.append('\n');
            }
            receipt.append("==============================================\n");
            receipt.append("Thank you for shopping at Urban Clothing!\n");
            receipt.append("==============================================\n");

            showReceiptDialog(this, receipt.toString(), "Receipt - Order complete");

            cartModel.setRowCount(0);
            lblTotal.setText("0");
            txtCash.setText("");
            if (txtChange != null) txtChange.setText("");
            if (txtTotal != null) txtTotal.setText("");
            loadProducts();
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {}
        }
    }//GEN-LAST:event_btnCheckoutActionPerformed

    private void txtPriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPriceActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPriceActionPerformed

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
            java.util.logging.Logger.getLogger(customertransaction.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(customertransaction.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(customertransaction.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(customertransaction.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new customertransaction().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddToCart;
    private javax.swing.JButton btnCheckout;
    private javax.swing.JComboBox<String> cmbPaymentMode;
    private javax.swing.JButton ratings;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JButton logout;
    private javax.swing.JButton orders;
    private javax.swing.JButton products;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblProducts;
    private javax.swing.JButton trackorder;
    private javax.swing.JTextField txtCash;
    private javax.swing.JTextField txtChange;
    private javax.swing.JTextField txtPrice;
    private javax.swing.JTextField txtProduct;
    private javax.swing.JTextField txtQty;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables
}
