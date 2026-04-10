package config;

import java.sql.Connection;
import java.sql.Statement;

/**
 * Initializes database schema for URBAN CLOTHING only.
 * Ensures tbl_products, tbl_orders, tbl_checkout, tbl_ratings exist with correct structure.
 */
public class DatabaseSetup {

    private static boolean initialized = false;

    public static void ensureSchema() {
        if (initialized) return;
        try (Connection conn = DBConnection.connectDB()) {
            if (conn == null) return;
            Statement stmt = conn.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS tbl_products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, description TEXT, " +
                "price REAL DEFAULT 0, quantity INTEGER DEFAULT 0, category TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS tbl_orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, product_id INTEGER, " +
                "product_name TEXT, quantity INTEGER DEFAULT 1, unit_price REAL, total REAL, " +
                "order_date TEXT, status TEXT DEFAULT 'Pending', order_group_id INTEGER, arrival_date TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS tbl_checkout (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, user_id INTEGER, " +
                "transaction_id TEXT, customer_name TEXT, phone_number TEXT, address TEXT, " +
                "payment_mode TEXT, checkout_date TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS tbl_ratings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER, user_id INTEGER, " +
                "product_id INTEGER, product_name TEXT, rating INTEGER DEFAULT 0, " +
                "created_at TEXT, review TEXT)");

            try {
                stmt.execute("ALTER TABLE tbl_orders ADD COLUMN order_group_id INTEGER");
            } catch (Exception ignore) {
                // column already present
            }
            try {
                stmt.execute("ALTER TABLE tbl_orders ADD COLUMN arrival_date TEXT");
            } catch (Exception ignore) {
                // column already present
            }

            initialized = true;
        } catch (Exception e) {
            System.err.println("DatabaseSetup: " + e.getMessage());
        }
    }
}
