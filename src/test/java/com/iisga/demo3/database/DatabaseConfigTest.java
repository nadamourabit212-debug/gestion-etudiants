package com.iisga.demo3.database;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {

    @Test
    void defaultConfigShouldUseSchoolManagementDatabase() {
        DatabaseConfig config = DatabaseConfig.defaultConfig();
        assertTrue(config.getJdbcUrl().contains("school_management"));
    }
}