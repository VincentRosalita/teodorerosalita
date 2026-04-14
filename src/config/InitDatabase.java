package config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class InitDatabase {

    public static void main(String[] args) {
        config.createAdminAccount();
        verifyCustomersSchema();
        System.out.println("Database initialized. InterCafe.db ready: users, membership_levels, customers.");
    }

    private static void verifyCustomersSchema() {
        try (Connection conn = config.connectDB()) {
            if (conn == null) return;
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("PRAGMA table_info(customers)");
            boolean hasUserId = false;
            while (rs.next()) {
                String name = rs.getString("name");
                if ("user_id".equalsIgnoreCase(name)) {
                    hasUserId = true;
                    break;
                }
            }
            System.out.println("customers.user_id column present: " + hasUserId);
        } catch (Exception e) {
            System.out.println("Schema verify failed: " + e.getMessage());
        }
    }
}
