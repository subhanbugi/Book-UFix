package booku.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    // Sesuaikan nama database kamu di sini
    private static final String URL = "jdbc:mysql://localhost:3306/booku_db";
    private static final String USER = "root"; // Default XAMPP
    private static final String PASSWORD = ""; // Default XAMPP biasanya kosong

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Gagal Konek Database: " + e.getMessage());
            return null;
        }
    }
}