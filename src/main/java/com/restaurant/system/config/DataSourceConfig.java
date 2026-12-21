package com.restaurant.system.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration
public class DataSourceConfig implements EnvironmentAware {
    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public DataSource dataSource() {
        String configuredUrl = firstNonBlank(
                environment.getProperty("DB_URL"),
                environment.getProperty("DATABASE_URL"),
                environment.getProperty("spring.datasource.url"));
        if (configuredUrl == null) {
            throw new IllegalStateException("Set DB_URL or DATABASE_URL to your PostgreSQL connection URL.");
        }

        String jdbcUrl = configuredUrl;
        String urlUsername = null;
        String urlPassword = null;
        if (configuredUrl.startsWith("postgres://") || configuredUrl.startsWith("postgresql://")) {
            URI uri = URI.create(configuredUrl);
            String host = uri.getHost();
            if (host == null) {
                throw new IllegalStateException("DATABASE_URL must include a PostgreSQL host.");
            }
            String port = uri.getPort() < 0 ? "" : ":" + uri.getPort();
            String path = uri.getRawPath() == null ? "" : uri.getRawPath();
            String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
            jdbcUrl = "jdbc:postgresql://" + host + port + path + query;
            if (uri.getUserInfo() != null) {
                String[] credentials = uri.getUserInfo().split(":", 2);
                urlUsername = decode(credentials[0]);
                if (credentials.length == 2) urlPassword = decode(credentials[1]);
            }
        }

        if (!jdbcUrl.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("DB_URL must be a jdbc:postgresql:// URL or DATABASE_URL must be a postgres:// URL.");
        }

        String username = firstNonBlank(environment.getProperty("DB_USERNAME"), environment.getProperty("SPRING_DATASOURCE_USERNAME"), urlUsername);
        String password = firstNonBlank(environment.getProperty("DB_PASSWORD"), environment.getProperty("SPRING_DATASOURCE_PASSWORD"), urlPassword);
        if (username == null || password == null) {
            throw new IllegalStateException("Set DB_USERNAME and DB_PASSWORD, or include credentials in DATABASE_URL.");
        }

        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .url(jdbcUrl)
                .username(username)
                .password(password)
                .build();
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value;
        }
        return null;
    }
}
