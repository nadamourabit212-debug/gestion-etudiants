package com.iisga.demo3.database;

public class DatabaseConfig {
    
    private final String jdbcUrl;
    private final String adminJdbcUrl;
    private final String username;
    private final String password;
    private final String driverClassName;

    public DatabaseConfig(String jdbcUrl, String adminJdbcUrl, String username, String password, String driverClassName) {
        this.jdbcUrl = jdbcUrl;
        this.adminJdbcUrl = adminJdbcUrl;
        this.username = username;
        this.password = password;
        this.driverClassName = driverClassName;
    }

    public String getJdbcUrl() { return jdbcUrl; }
    public String getAdminJdbcUrl() { return adminJdbcUrl; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getDriverClassName() { return driverClassName; }

    // ===== CONFIGURATION AVEC schoolbase =====
    public static DatabaseConfig defaultConfig() {
        return new DatabaseConfig(
            "jdbc:mysql://localhost:3306/schoolbase?useSSL=false&serverTimezone=UTC",
            "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC",
            "root",
            "",
            "com.mysql.cj.jdbc.Driver"
        );
    }

    public boolean isValid() {
        return jdbcUrl != null && !jdbcUrl.isBlank()
            && username != null && !username.isBlank()
            && driverClassName != null && !driverClassName.isBlank();
    }

    @Override
    public String toString() {
        return "DatabaseConfig{" +
                "jdbcUrl='" + jdbcUrl + '\'' +
                ", username='" + username + '\'' +
                '}';
    }
}