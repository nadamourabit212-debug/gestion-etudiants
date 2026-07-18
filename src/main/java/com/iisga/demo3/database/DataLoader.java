package com.iisga.demo3.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DataLoader {
    private final DatabaseController databaseController;

    public DataLoader() {
        this.databaseController = new DatabaseController();
    }

    public void loadSampleData() throws SQLException, IOException {
        loadSqlResource("/sql/sample-data.sql");
    }

    public void loadSqlResource(String resourcePath) throws SQLException, IOException {
        String sql = loadResource(resourcePath);
        List<String> statements = splitSqlStatements(sql);

        try (Connection connection = databaseController.getConnection(); Statement statement = connection.createStatement()) {
            for (String sqlStatement : statements) {
                if (!sqlStatement.isBlank()) {
                    statement.execute(sqlStatement);
                }
            }
        }
    }

    private String loadResource(String resourcePath) throws IOException {
        try (InputStream inputStream = getClass().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines()
                        .map(String::trim)
                        .filter(line -> !line.isBlank())
                        .filter(line -> !line.startsWith("--"))
                        .collect(Collectors.joining("\n"));
            }
        }
    }

    private List<String> splitSqlStatements(String sql) {
        return Arrays.stream(sql.split(";"))
                .map(String::trim)
                .filter(statement -> !statement.isBlank())
                .collect(Collectors.toList());
    }
}
