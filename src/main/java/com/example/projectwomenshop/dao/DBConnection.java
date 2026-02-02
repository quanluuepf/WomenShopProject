package com.example.projectwomenshop.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.InputStream;

public class DBConnection {
    private static DBConnection instance;
    private Connection connection;
    private final String url = "jdbc:mysql://localhost:3306/womenshop";
    private final String username = "root";
    private final String password = "";

    private DBConnection() {
        try {
            // Check if database exists, create if not
            createDatabaseIfNotExists();

            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Database connected successfully.");

            // Initialize tables
            initializeDatabase();

        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }

    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        } else {
            try {
                if (instance.getConnection().isClosed()) {
                    instance = new DBConnection();
                }
            } catch (SQLException e) {
                instance = new DBConnection();
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createDatabaseIfNotExists() {
        String serverUrl = "jdbc:mysql://localhost:3306/";
        try (Connection conn = DriverManager.getConnection(serverUrl, username, password);
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS womenshop");
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
        }
    }

    private void initializeDatabase() {
        // Read schema.sql and execute
        try (InputStream is = getClass().getResourceAsStream("/database/schema.sql")) {
            if (is == null) {
                System.out.println("Schema file not found.");
                return;
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                    Statement statement = connection.createStatement()) {

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("--") || line.trim().isEmpty()) {
                        continue;
                    }
                    sb.append(line);
                    if (line.trim().endsWith(";")) {
                        statement.execute(sb.toString());
                        sb = new StringBuilder();
                    }
                }
            }
        } catch (IOException | SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
}
