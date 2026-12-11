package com.todolist.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PostgresDataSourceConfigurationTest {

    @Test
    void convertsRemotePostgresUriAndRequiresSsl() {
        assertEquals(
                "jdbc:postgresql://db.example.com:5432/todos?connectTimeout=10&sslmode=require",
                PostgresDataSourceConfiguration.toJdbcUrl(
                        "postgresql://user:pass@db.example.com:5432/todos?sslmode=disable&connectTimeout=10"));
    }

    @Test
    void disablesSslForLocalPostgres() {
        assertEquals(
                "jdbc:postgresql://localhost:5432/todolist?sslmode=disable",
                PostgresDataSourceConfiguration.toJdbcUrl(
                        "postgresql://user:pass@localhost:5432/todolist?sslmode=require"));
    }

    @Test
    void identifiesOnlyLoopbackDatabaseHostsAsLocal() {
        org.junit.jupiter.api.Assertions.assertTrue(PostgresDataSourceConfiguration.isLocalHost("localhost"));
        org.junit.jupiter.api.Assertions.assertTrue(PostgresDataSourceConfiguration.isLocalHost("127.0.0.1"));
        org.junit.jupiter.api.Assertions.assertTrue(PostgresDataSourceConfiguration.isLocalHost("[::1]"));
        org.junit.jupiter.api.Assertions.assertFalse(PostgresDataSourceConfiguration.isLocalHost("db.prisma.io"));
    }
}
