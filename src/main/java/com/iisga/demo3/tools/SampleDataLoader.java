package com.iisga.demo3.tools;

import com.iisga.demo3.database.DataLoader;
import com.iisga.demo3.database.DatabaseController;

import java.io.IOException;
import java.sql.SQLException;

public class SampleDataLoader {
    public static void main(String[] args) {
        try {
            DatabaseController databaseController = new DatabaseController();
            System.out.println("Resetting database...");
            try (var adminConnection = databaseController.getAdminConnection(); var statement = adminConnection.createStatement()) {
                statement.execute("DROP DATABASE IF EXISTS schoolbase");
            }

            System.out.println("Initializing schema...");
            databaseController.initializeSchema();

            DataLoader loader = new DataLoader();
            System.out.println("Loading sample data...");
            loader.loadSampleData();
            System.out.println("Sample data loaded successfully.");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}