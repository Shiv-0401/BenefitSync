package com.benefitsync.api.support;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Test-only. Runs whenever an integration test starts the application:
 * records which database the tests really use (target/test-database.txt)
 * and, if benefitsync.test.expected-database is set (CI sets
 * BENEFITSYNC_TEST_EXPECTEDDATABASE=PostgreSQL), refuses to start on any
 * other database, so every integration test fails instead of silently
 * running on H2.
 */
@Component
class ExpectedDatabaseGuard {
    private static final Logger log = LoggerFactory.getLogger(ExpectedDatabaseGuard.class);

    ExpectedDatabaseGuard(DataSource dataSource,
                          @Value("${benefitsync.test.expected-database:}") String expected) throws SQLException, IOException {
        String actual;
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            actual = meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion();
        }
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "test-database.txt"), actual + System.lineSeparator());
        log.info("Integration tests are running against: {}", actual);

        if (!expected.isBlank() && !actual.toLowerCase().startsWith(expected.toLowerCase())) {
            throw new IllegalStateException("Integration tests must run against " + expected + " but are running against " + actual);
        }
    }
}
