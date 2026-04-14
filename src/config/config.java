/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class config {
    
    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC"); // Load the SQLite JDBC driver
            con = DriverManager.getConnection("jdbc:sqlite:InterCafe.db"); // Establish connection
            System.out.println("Connection Successful");
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e);
        }
        return con;
    }
    
   
public void addRecord(String sql, Object... values) {
    try (Connection conn = this.connectDB(); // Use the connectDB method
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        // Loop through the values and set them in the prepared statement dynamically
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Integer) {
                pstmt.setInt(i + 1, (Integer) values[i]); // If the value is Integer
            } else if (values[i] instanceof Double) {
                pstmt.setDouble(i + 1, (Double) values[i]); // If the value is Double
            } else if (values[i] instanceof Float) {
                pstmt.setFloat(i + 1, (Float) values[i]); // If the value is Float
            } else if (values[i] instanceof Long) {
                pstmt.setLong(i + 1, (Long) values[i]); // If the value is Long
            } else if (values[i] instanceof Boolean) {
                pstmt.setBoolean(i + 1, (Boolean) values[i]); // If the value is Boolean
            } else if (values[i] instanceof java.util.Date) {
                pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime())); // If the value is Date
            } else if (values[i] instanceof java.sql.Date) {
                pstmt.setDate(i + 1, (java.sql.Date) values[i]); // If it's already a SQL Date
            } else if (values[i] instanceof java.sql.Timestamp) {
                pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]); // If the value is Timestamp
            } else {
                pstmt.setString(i + 1, values[i].toString()); // Default to String for other types
            }
        }

        pstmt.executeUpdate();
        System.out.println("Record added successfully!");
    } catch (SQLException e) {
        System.out.println("Error adding record: " + e.getMessage());
    }
}

/**
 * Creates the default admin account if it doesn't exist
 * Default credentials: username = "admin", password = "admin"
 */
public static void createAdminAccount() {
    try (Connection conn = connectDB()) {
        if (conn == null) {
            System.out.println("Failed to connect to database for admin creation");
            return;
        }

        // Create users table if it doesn't exist
        String createTableSql = "CREATE TABLE IF NOT EXISTS users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "username TEXT UNIQUE NOT NULL, " +
            "password TEXT NOT NULL, " +
            "email TEXT NOT NULL, " +
            "role TEXT DEFAULT 'user')";
        java.sql.Statement stmt = conn.createStatement();
        java.sql.ResultSet rs;
        stmt.execute(createTableSql);

        // Create membership_levels table (required by admin dashboard)
        String createMembershipTableSql = "CREATE TABLE IF NOT EXISTS membership_levels (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "discount_pct REAL DEFAULT 0, " +
            "discount_amount REAL DEFAULT 0)";
        stmt.execute(createMembershipTableSql);

        // Create customers table (matches admin dashboard). user_id links to users so they can access View Balance.
        String createCustomersTableSql = "CREATE TABLE IF NOT EXISTS customers (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "full_name TEXT NOT NULL, " +
            "membership_id INTEGER NOT NULL DEFAULT 1, " +
            "balance REAL DEFAULT 0, " +
            "total_topup REAL DEFAULT 0, " +
            "spending REAL DEFAULT 0, " +
            "duration_minutes INTEGER DEFAULT 0, " +
            "user_id INTEGER, " +
            "FOREIGN KEY (membership_id) REFERENCES membership_levels(id), " +
            "FOREIGN KEY (user_id) REFERENCES users(id))";
        stmt.execute(createCustomersTableSql);
        // Add user_id to existing DBs that don't have it (SQLite can't ALTER TABLE to add UNIQUE)
        try {
            stmt.execute("ALTER TABLE customers ADD COLUMN user_id INTEGER");
        } catch (Exception ignored) { /* column already exists */ }
        // Ensure uniqueness for linked users (multiple NULLs are allowed)
        try {
            stmt.execute("CREATE UNIQUE INDEX IF NOT EXISTS idx_customers_user_id ON customers(user_id)");
        } catch (Exception ignored) { /* best-effort */ }

        // Add spending + duration to existing DBs
        try {
            stmt.execute("ALTER TABLE customers ADD COLUMN total_topup REAL DEFAULT 0");
        } catch (Exception ignored) { /* column already exists */ }
        try {
            stmt.execute("ALTER TABLE customers ADD COLUMN spending REAL DEFAULT 0");
        } catch (Exception ignored) { /* column already exists */ }
        try {
            stmt.execute("ALTER TABLE customers ADD COLUMN duration_minutes INTEGER DEFAULT 0");
        } catch (Exception ignored) { /* column already exists */ }

        // Backfill total_topup for existing records (best effort)
        // If previous versions used `spending` as total top-up, keep that; otherwise fall back to current balance.
        try {
            stmt.executeUpdate(
                "UPDATE customers " +
                "SET total_topup = CASE " +
                "  WHEN total_topup IS NULL OR total_topup = 0 THEN " +
                "    CASE WHEN spending IS NOT NULL AND spending > 0 THEN spending ELSE balance END " +
                "  ELSE total_topup " +
                "END"
            );
        } catch (Exception ignored) { /* best-effort */ }

        // Session tracking (deduct balance while user is active)
        String createSessionsSql = "CREATE TABLE IF NOT EXISTS customer_sessions (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "customer_id INTEGER NOT NULL, " +
            "user_id INTEGER NOT NULL, " +
            "start_ts TEXT NOT NULL, " +
            "end_ts TEXT, " +
            "last_tick_ts TEXT NOT NULL, " +
            "minutes_used INTEGER DEFAULT 0, " +
            "cost REAL DEFAULT 0, " +
            "FOREIGN KEY (customer_id) REFERENCES customers(id), " +
            "FOREIGN KEY (user_id) REFERENCES users(id))";
        stmt.execute(createSessionsSql);
        try {
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_customer_sessions_open ON customer_sessions(user_id, end_ts)");
        } catch (Exception ignored) { /* best-effort */ }

        // Seed membership levels if empty (NORMAL, Silver, Gold, Platinum as on admin dashboard)
        rs = stmt.executeQuery("SELECT COUNT(*) FROM membership_levels");
        rs.next();
        if (rs.getInt(1) == 0) {
            stmt.executeUpdate("INSERT INTO membership_levels (name, discount_pct, discount_amount) VALUES ('NORMAL', 0, 0)");
            stmt.executeUpdate("INSERT INTO membership_levels (name, discount_pct, discount_amount) VALUES ('Silver VIP Card', 0.05, 5)");
            stmt.executeUpdate("INSERT INTO membership_levels (name, discount_pct, discount_amount) VALUES ('Gold VIP Card', 0.10, 10)");
            stmt.executeUpdate("INSERT INTO membership_levels (name, discount_pct, discount_amount) VALUES ('Platinum VIP Card', 0.15, 15)");
        }
        rs.close();

        // Seed one sample customer if table is empty (Card No. 1 for testing admin dashboard)
        rs = stmt.executeQuery("SELECT COUNT(*) FROM customers");
        rs.next();
        if (rs.getInt(1) == 0) {
            stmt.executeUpdate("INSERT INTO customers (full_name, membership_id, balance) VALUES ('Sample Customer', 1, 0)");
        }
        rs.close();

        // Check if admin account already exists
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        rs = stmt.executeQuery(checkSql);
        rs.next();
        int count = rs.getInt(1);

        if (count == 0) {
            // Create admin account
            String insertSql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(insertSql);
            pst.setString(1, "admin");
            pst.setString(2, "admin");
            pst.setString(3, "admin@intercafe.com");
            pst.setString(4, "admin");
            pst.executeUpdate();
            System.out.println("Admin account created successfully!");
            System.out.println("Default credentials: username = 'admin', password = 'admin'");
        } else {
            System.out.println("Admin account already exists.");
        }

    } catch (Exception e) {
        System.out.println("Error creating admin account: " + e.getMessage());
    }
}

    
}
