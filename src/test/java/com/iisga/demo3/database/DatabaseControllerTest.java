package com.iisga.demo3.database;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseControllerTest {

    @Test
    void defaultConfigShouldPointToSchoolbaseDatabase() {
        DatabaseConfig config = DatabaseConfig.defaultConfig();
        assertTrue(config.getJdbcUrl().contains("schoolbase"));
    }
}
