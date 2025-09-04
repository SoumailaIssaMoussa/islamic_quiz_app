package com.islamic_game.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // SQLite file (will be created automatically in the project folder)
    private static final String DB_URL = "jdbc:sqlite:islamic_game.db";

    // Method to establish the connection
    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("✅ Connection to SQLite successful!");
        } catch (SQLException e) {
            System.out.println("❌ Error connecting to SQLite: " + e.getMessage());
        }
        return conn;
    }

    // Main method to test the connection
    public static void main(String[] args) {
        connect();
    }
}
