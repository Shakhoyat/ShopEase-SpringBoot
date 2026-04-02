package com.mini_markerplace.shopease.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
@Profile("prod")
public class DataSourceConfig {

    @Value("${DATABASE_URL:#{null}}")
    private String databaseUrl;

    @Value("${spring.datasource.url:#{null}}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String username;

    @Value("${spring.datasource.password:}")
    private String password;

    @Value("${HIKARI_MAX_POOL_SIZE:20}")
    private int maxPoolSize;

    @Value("${HIKARI_MIN_IDLE:5}")
    private int minIdle;

    @Value("${HIKARI_CONN_TIMEOUT:30000}")
    private long connectionTimeout;

    @Value("${HIKARI_IDLE_TIMEOUT:600000}")
    private long idleTimeout;

    @Value("${HIKARI_MAX_LIFETIME:1800000}")
    private long maxLifetime;

    @Bean
    @Primary
    public DataSource dataSource() {
        String rawUrl = (databaseUrl != null) ? databaseUrl : datasourceUrl;
        if (rawUrl == null) {
            throw new IllegalStateException(
                "No database URL configured. Set DATABASE_URL environment variable.");
        }

        String jdbcUrl = rawUrl.startsWith("jdbc:") ? rawUrl : "jdbc:" + rawUrl;

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setDriverClassName("org.postgresql.Driver");

        // Parse credentials from URL if not provided separately
        if (!username.isEmpty()) {
            config.setUsername(username);
        }
        if (!password.isEmpty()) {
            config.setPassword(password);
        }

        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(minIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);

        return new HikariDataSource(config);
    }
}
