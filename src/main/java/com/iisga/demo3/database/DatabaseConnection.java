package com.iisga.demo3.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnection {
    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            LOGGER.info("✅ Driver MySQL chargé");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "❌ Driver MySQL non trouvé", e);
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        DatabaseConfig config = DatabaseConfig.defaultConfig();
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUsername(),
                config.getPassword()
            );
            LOGGER.info("✅ Connexion à la base 'schoolbase' établie");
        }
        return connection;
    }

    public Connection getAdminConnection() throws SQLException {
        DatabaseConfig config = DatabaseConfig.defaultConfig();
        return DriverManager.getConnection(
            config.getAdminJdbcUrl(),
            config.getUsername(),
            config.getPassword()
        );
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.info("Connexion fermée");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erreur fermeture", e);
        }
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}