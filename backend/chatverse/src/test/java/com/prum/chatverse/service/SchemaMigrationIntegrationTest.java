package com.prum.chatverse.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
class SchemaMigrationIntegrationTest {
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void upgradeRequiresExplicitBaselineAndPreservesData(boolean legacySearch) {
        String schema = legacySearch ? "with_search" : "without_search";
        var dataSource = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        var jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("CREATE SCHEMA " + schema);
        dataSource.setSchema(schema);
        new ResourceDatabasePopulator(new ClassPathResource("m1.sql")).execute(dataSource);
        if (legacySearch) {
            jdbc.execute("""
                    ALTER TABLE post ADD COLUMN search_vector tsvector
                    GENERATED ALWAYS AS (to_tsvector('english', content)) STORED
                    """);
            jdbc.execute("CREATE INDEX post_search_indx ON post USING gin(search_vector)");
        }
        jdbc.update("INSERT INTO users(username, followers, following) VALUES ('alice', 0, 0)");
        jdbc.update("INSERT INTO api_key(key_owner_id, key_name, is_active) VALUES (1, 'fixture', false)");
        jdbc.update("""
                INSERT INTO post(author_id, content, comments_count, likes, dislikes)
                VALUES (1, 'Foxes', 0, 1, 0), (1, 'Empty', 9, 0, 0)
                """);
        jdbc.update("INSERT INTO comment(author_id, post_id, content) VALUES (1, 1, 'one'), (1, 1, 'two')");
        jdbc.update("INSERT INTO likes(liker_id, post_id) VALUES (1, 1)");

        Flyway flyway = Flyway.configure().dataSource(dataSource).schemas(schema).load();
        assertThrows(FlywayException.class, flyway::migrate);
        flyway.baseline();
        assertEquals(2, flyway.migrate().migrationsExecuted);
        assertEquals(0, Flyway.configure().dataSource(dataSource).schemas(schema).load().migrate().migrationsExecuted);

        assertEquals(List.of(2, 0), jdbc.queryForList("SELECT comments_count FROM post ORDER BY id", Integer.class));
        assertEquals(List.of("one", "two"), jdbc.queryForList("SELECT content FROM comment ORDER BY id", String.class));
        assertEquals("alice", jdbc.queryForObject("""
                SELECT u.username FROM users u JOIN api_key a ON a.key_owner_id = u.id
                JOIN likes l ON l.liker_id = u.id JOIN post p ON p.id = l.post_id
                WHERE NOT a.is_active AND a.key_name = 'fixture' AND p.likes = 1 AND p.id = 1
                AND p.search_vector @@ plainto_tsquery('english', 'fox')
                """, String.class));
        assertEquals(3L, jdbc.queryForObject("""
                INSERT INTO post(author_id, content, comments_count, likes, dislikes)
                VALUES (1, 'Next', 0, 0, 0) RETURNING id
                """, Long.class));
    }
}
