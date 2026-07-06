package com.chatapp.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:chatapp.db";
    private static boolean initialized = false;

    static {
        try {
            // Load the SQLite JDBC driver class
            Class.forName("org.sqlite.JDBC");
            initializeDatabase();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private static synchronized void initializeDatabase() {
        if (initialized) return;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("schema.sql");
            if (is == null) {
                throw new RuntimeException("schema.sql not found in resources!");
            }

            String schemaSql;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                schemaSql = reader.lines().collect(Collectors.joining("\n"));
            }

            // Split queries by semicolon and execute them
            String[] queries = schemaSql.split(";");
            for (String query : queries) {
                if (query.trim().isEmpty()) continue;
                stmt.execute(query);
            }

            initialized = true;
            System.out.println("Database tables initialized successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error initializing database schema", e);
        }
    }
}
