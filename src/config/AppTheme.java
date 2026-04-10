package config;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Urban Clothing — split UI: light lavender sidebar, black content, white controls (reference GUI).
 */
public final class AppTheme {

    private AppTheme() {}

    /** Left sidebar / login form panel (~#9BA3FF) */
    public static final Color SIDEBAR_BG     = new Color(0x9B, 0xA3, 0xFF);
    /** Pure black main area */
    public static final Color BLACK          = new Color(0x00, 0x00, 0x00);
    public static final Color BLACK_SOFT     = BLACK;
    /** Text on purple sidebar */
    public static final Color SIDEBAR_TEXT   = Color.WHITE;
    /** Text on black content */
    public static final Color TEXT_ON_BLACK  = Color.WHITE;
    public static final Color TEXT_MUTED     = new Color(0xCC, 0xCC, 0xCC);

    public static final Color CONTENT_BG     = BLACK;
    public static final Color CARD_BG        = new Color(0x12, 0x12, 0x12);
    /** Nav / primary selection highlight (visible on white nav buttons) */
    public static final Color ACCENT         = new Color(0x7B, 0x83, 0xE8);
    public static final Color ACCENT_HOVER   = new Color(0x8B, 0x93, 0xF5);
    /** Legacy names — mapped to new palette */
    public static final Color VIOLET         = ACCENT;
    public static final Color VIOLET_BRIGHT  = ACCENT_HOVER;
    public static final Color VIOLET_DARK    = new Color(0x5A, 0x62, 0xC9);

    public static final Color TABLE_HEADER_BG = new Color(0x2C, 0x2C, 0x2C);
    public static final Color TABLE_GRID      = new Color(0x44, 0x44, 0x44);

    /** White nav buttons; logout uses soft red text on white */
    public static final Color NAV_BUTTON_BG   = Color.WHITE;
    public static final Color NAV_BUTTON_FG   = Color.BLACK;
    public static final Color LOGOUT_FG       = new Color(0xC4, 0x30, 0x30);

    public static final Color INPUT_BG        = Color.WHITE;
    public static final Color INPUT_FG        = Color.BLACK;

    public static final Color BORDER_SUBTLE   = new Color(0xC8, 0xC8, 0xD8);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_NAV     = new Font("Segoe UI", Font.BOLD, 13);

    public static final Color TEXT_PRIMARY   = TEXT_ON_BLACK;
    public static final Color TEXT_SECONDARY = TEXT_MUTED;
    /** Logout nav: white background (same as nav), red text */
    public static final Color LOGOUT_BG      = NAV_BUTTON_BG;

    public static void styleSidebarPanel(JPanel panel) {
        if (panel != null) {
            panel.setBackground(SIDEBAR_BG);
            panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_SUBTLE));
        }
    }

    public static void styleContentPanel(JPanel panel) {
        if (panel != null) {
            panel.setBackground(CONTENT_BG);
        }
    }

    public static void styleNavButton(JButton btn, boolean isLogout) {
        if (btn == null) return;
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setFont(FONT_NAV);
        btn.setBackground(NAV_BUTTON_BG);
        btn.setForeground(isLogout ? LOGOUT_FG : NAV_BUTTON_FG);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    /** Reset nav row after hover — white buttons on lavender sidebar */
    public static void styleNavButtonDefaults(JButton btn, boolean isLogout) {
        if (btn == null) return;
        btn.setBackground(NAV_BUTTON_BG);
        btn.setForeground(isLogout ? LOGOUT_FG : NAV_BUTTON_FG);
    }

    /** Login / Update / Edit — white rectangle, black text */
    public static void stylePrimaryButton(JButton btn) {
        if (btn == null) return;
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setFont(new Font(FONT_BODY.getName(), Font.BOLD, FONT_BODY.getSize()));
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    /** On black content: white button, black text */
    public static void styleSecondaryButton(JButton btn) {
        if (btn == null) return;
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setFont(FONT_BODY);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    public static void styleTextField(javax.swing.JTextField tf) {
        if (tf == null) return;
        tf.setBackground(INPUT_BG);
        tf.setForeground(INPUT_FG);
        tf.setCaretColor(INPUT_FG);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static void stylePasswordField(javax.swing.JPasswordField pf) {
        if (pf == null) return;
        pf.setBackground(INPUT_BG);
        pf.setForeground(INPUT_FG);
        pf.setCaretColor(INPUT_FG);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static void styleTable(JTable table) {
        if (table == null) return;
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(TABLE_GRID);
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setOpaque(true);
            header.setBackground(TABLE_HEADER_BG);
            header.setForeground(Color.WHITE);
            header.setFont(FONT_HEADING);
            header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
            header.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    c.setBackground(TABLE_HEADER_BG);
                    c.setForeground(Color.WHITE);
                    c.setFont(FONT_HEADING);
                    c.setOpaque(true);
                    c.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT),
                            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
                    return c;
                }
            });
        }
    }

    public static void setGlobalDefaults() {
        UIManager.put("Panel.background", CONTENT_BG);
        UIManager.put("Table.background", CARD_BG);
        UIManager.put("Table.gridColor", TABLE_GRID);
        UIManager.put("TableHeader.background", TABLE_HEADER_BG);
        UIManager.put("TableHeader.font", FONT_HEADING);
    }
}
