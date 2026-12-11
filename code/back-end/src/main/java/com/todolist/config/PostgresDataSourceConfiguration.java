package com.todolist.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class PostgresDataSourceConfiguration {

    @Bean
    DataSource dataSource(Environment environment) {
        String databaseUrl = environment.getRequiredProperty("DATABASE_URL");
        URI uri = parseUri(databaseUrl);
        boolean localDatabase = isLocalHost(uri.getHost());

        if (environment.matchesProfiles("local") && !localDatabase) {
            throw new IllegalArgumentException(
                    "The local profile only allows DATABASE_URL hosts localhost, 127.0.0.1, or ::1");
        }

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(toJdbcUrl(databaseUrl));

        String userInfo = uri.getRawUserInfo();
        if (userInfo != null) {
            String[] credentials = userInfo.split(":", 2);
            dataSource.setUsername(decode(credentials[0]));
            if (credentials.length == 2) {
                dataSource.setPassword(decode(credentials[1]));
            }
        }
        
        dataSource.setMaximumPoolSize(5);
        return dataSource;
    }

    static String toJdbcUrl(String databaseUrl) {
        URI uri = parseUri(databaseUrl);
        String host = uri.getHost();
        if (host.contains(":") && !host.startsWith("[")) {
            host = "[" + host + "]";
        }
        int port = uri.getPort() < 0 ? 5432 : uri.getPort();
        return "jdbc:postgresql://" + host + ":" + port + uri.getRawPath()
                + "?" + jdbcQuery(uri.getRawQuery(), isLocalHost(uri.getHost()));
    }

    static boolean isLocalHost(String host) {
        String normalizedHost = host.toLowerCase(Locale.ROOT);
        if (normalizedHost.startsWith("[") && normalizedHost.endsWith("]")) {
            normalizedHost = normalizedHost.substring(1, normalizedHost.length() - 1);
        }
        return "localhost".equals(normalizedHost)
                || "127.0.0.1".equals(normalizedHost)
                || "::1".equals(normalizedHost);
    }

    private static URI parseUri(String databaseUrl) {
        URI uri;
        try {
            uri = URI.create(databaseUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("DATABASE_URL must be a valid PostgreSQL connection URI", exception);
        }

        String scheme = uri.getScheme();
        if (!("postgres".equalsIgnoreCase(scheme) || "postgresql".equalsIgnoreCase(scheme))
                || uri.getHost() == null || uri.getRawPath() == null || uri.getRawPath().length() < 2) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must use postgres:// or postgresql:// and include a host and database");
        }
        return uri;
    }

    private static String jdbcQuery(String rawQuery, boolean localDatabase) {
        List<String> parameters = new ArrayList<>();
        if (rawQuery != null && !rawQuery.isBlank()) {
            for (String parameter : rawQuery.split("&")) {
                String name = parameter.split("=", 2)[0];
                if (!"sslmode".equalsIgnoreCase(decode(name))) {
                    parameters.add(parameter);
                }
            }
        }
        parameters.add(localDatabase ? "sslmode=disable" : "sslmode=require");
        return String.join("&", parameters);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
