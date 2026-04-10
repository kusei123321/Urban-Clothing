package config;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import mysystem.dashboard;
import mysystem.login;
import mysystem.userprofile;

/**
 * Protects screens by role: admin-only screens redirect non-admins to user profile;
 * user-only screens redirect admins to admin dashboard.
 */
public class AuthGuard {

    public static void protect(JFrame frame) {
        if (!UserSession.isLoggedIn) {
            JOptionPane.showMessageDialog(frame, "You must log in first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
            frame.dispose();
            SwingUtilities.invokeLater(() -> new login().setVisible(true));
        }
    }

    /** Use on admin-only screens (dashboard, products, admin orders, manage user). */
    public static void protectAdmin(JFrame frame) {
        if (!UserSession.isLoggedIn) {
            JOptionPane.showMessageDialog(frame, "You must log in first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
            frame.dispose();
            SwingUtilities.invokeLater(() -> new login().setVisible(true));
            return;
        }
        if (!isAdmin()) {
            JOptionPane.showMessageDialog(frame, "Admin access only.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            frame.dispose();
            SwingUtilities.invokeLater(() -> new userprofile().setVisible(true));
        }
    }

    /** Use on user-only screens (user profile, shop/transaction, track order). */
    public static void protectUser(JFrame frame) {
        if (!UserSession.isLoggedIn) {
            JOptionPane.showMessageDialog(frame, "You must log in first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
            frame.dispose();
            SwingUtilities.invokeLater(() -> new login().setVisible(true));
            return;
        }
        if (isAdmin()) {
            frame.dispose();
            SwingUtilities.invokeLater(() -> new dashboard().setVisible(true));
        }
    }

    public static boolean isAdmin() {
        if (UserSession.role == null) return false;
        String r = UserSession.role.trim().toLowerCase();
        return "admin".equals(r) || "administrator".equals(r);
    }
}
