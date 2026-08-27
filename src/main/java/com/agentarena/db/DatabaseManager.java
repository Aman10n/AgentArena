package com.agentarena.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/";
    private static final String DEFAULT_DB_NAME = "agent_arena";
    private static final String DEFAULT_DB_USER = "root";

    private static DatabaseManager instance;
    private Connection connection;
    private boolean connected;

    private DatabaseManager() {
        if (!Boolean.parseBoolean(readConfig("agentarena.db.enabled", "AGENT_ARENA_DB_ENABLED", "true"))) {
            System.out.println("[DB] Persistence disabled by configuration; running in offline mode.");
            return;
        }

        String dbUrl = normalizeBaseUrl(readConfig("agentarena.db.url", "AGENT_ARENA_DB_URL", DEFAULT_DB_URL));
        String dbName = readConfig("agentarena.db.name", "AGENT_ARENA_DB_NAME", DEFAULT_DB_NAME);
        String dbUser = readConfig("agentarena.db.user", "AGENT_ARENA_DB_USER", DEFAULT_DB_USER);
        String dbPassword = readConfig("agentarena.db.password", "AGENT_ARENA_DB_PASSWORD", "");

        if (!dbName.matches("[A-Za-z0-9_]+")) {
            System.err.println("[DB] Invalid database name; running in offline mode.");
            return;
        }

        DriverManager.setLoginTimeout(3);
        try {
            try (Connection serverConnection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                 Statement statement = serverConnection.createStatement()) {
                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName + "`");
            }

            connection = DriverManager.getConnection(dbUrl + dbName, dbUser, dbPassword);
            createTables();
            connected = true;
            System.out.println("[DB] Connected to MySQL database: " + dbName);
        } catch (SQLException e) {
            System.err.println("[DB] MySQL connection failed: " + e.getMessage());
            System.err.println("[DB] Running in offline mode - no data will be persisted.");
        }
    }

    private static String readConfig(String propertyName, String environmentName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }
        return defaultValue;
    }

    private static String normalizeBaseUrl(String url) {
        return url.endsWith("/") ? url : url + "/";
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void createTables() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS simulation_runs (
                id INT AUTO_INCREMENT PRIMARY KEY,
                environment VARCHAR(50) NOT NULL,
                algorithm VARCHAR(50) NOT NULL,
                success_status VARCHAR(50) NOT NULL,
                nodes_evaluated INT DEFAULT 0,
                path_cost DOUBLE DEFAULT 0.0,
                time_ms BIGINT DEFAULT 0,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """;
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void logRun(String environment, String algorithm, String successStatus, int nodesEvaluated, double pathCost, long timeMs) {
        if (!connected) return;
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO simulation_runs "
                    + "(environment, algorithm, success_status, nodes_evaluated, path_cost, time_ms) "
                    + "VALUES (?, ?, ?, ?, ?, ?)")) {
            statement.setString(1, environment);
            statement.setString(2, algorithm);
            statement.setString(3, successStatus);
            statement.setInt(4, nodesEvaluated);
            statement.setDouble(5, pathCost);
            statement.setLong(6, timeMs);
            statement.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Failed to log run: " + e.getMessage());
        }
    }

    public List<Object[]> getAllRuns() {
        List<Object[]> runs = new ArrayList<>();
        if (!connected) return runs;
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                 "SELECT id, environment, algorithm, success_status, nodes_evaluated, "
                     + "path_cost, time_ms, timestamp FROM simulation_runs ORDER BY id DESC")) {
            while (resultSet.next()) {
                runs.add(new Object[]{
                    resultSet.getInt("id"),
                    resultSet.getString("environment"),
                    resultSet.getString("algorithm"),
                    resultSet.getString("success_status"),
                    resultSet.getInt("nodes_evaluated"),
                    resultSet.getDouble("path_cost"),
                    resultSet.getLong("time_ms"),
                    resultSet.getTimestamp("timestamp")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DB] Failed to fetch runs: " + e.getMessage());
        }
        return runs;
    }

    public int getTotalSimulations() {
        if (!connected) return 0;
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM simulation_runs")) {
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException e) {
            return 0;
        }
    }

    public double getWinRate() {
        if (!connected) return 0.0;
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                "SELECT COUNT(CASE WHEN success_status IN ('Reached Goal', 'Won Game', 'Solved') THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0) FROM simulation_runs"
            )) {
            resultSet.next();
            return resultSet.getDouble(1);
        } catch (SQLException e) {
            return 0.0;
        }
    }

    public double getAvgNodesExpanded() {
        if (!connected) return 0.0;
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT AVG(nodes_evaluated) FROM simulation_runs")) {
            resultSet.next();
            return resultSet.getDouble(1);
        } catch (SQLException e) {
            return 0.0;
        }
    }

    public void close() {
        if (connected && connection != null) {
            try {
                connection.close();
                connected = false;
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
