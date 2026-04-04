package com.minimarketplace.config;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URISyntaxException;

@Configuration
@Profile("!test")
@Slf4j
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource dataSource(Environment environment) {
        String url = firstNonBlank(
                environment.getProperty("SPRING_DATASOURCE_URL"),
                environment.getProperty("JDBC_DATABASE_URL")
        );
        String urlSource = StringUtils.hasText(url) ? "SPRING_DATASOURCE_URL/JDBC_DATABASE_URL" : null;

        String username = firstNonBlank(
                environment.getProperty("SPRING_DATASOURCE_USERNAME"),
                environment.getProperty("JDBC_DATABASE_USERNAME"),
                environment.getProperty("PGUSER"),
                environment.getProperty("DB_USERNAME")
        );

        String password = firstNonBlank(
                environment.getProperty("SPRING_DATASOURCE_PASSWORD"),
                environment.getProperty("JDBC_DATABASE_PASSWORD"),
                environment.getProperty("PGPASSWORD"),
                environment.getProperty("DB_PASSWORD")
        );

        if (!StringUtils.hasText(url)) {
            DatabaseUrlParts parts = parseDatabaseUrl(environment.getProperty("DATABASE_URL"));
            if (parts != null) {
                url = parts.jdbcUrl();
                urlSource = "DATABASE_URL";
                if (!StringUtils.hasText(username)) {
                    username = parts.username();
                }
                if (!StringUtils.hasText(password)) {
                    password = parts.password();
                }
            }
        }

        if (!StringUtils.hasText(url)) {
            String host = firstNonBlank(environment.getProperty("PGHOST"), environment.getProperty("DB_HOST"), "localhost");
            String port = firstNonBlank(environment.getProperty("PGPORT"), environment.getProperty("DB_PORT"), "5432");
            String database = firstNonBlank(environment.getProperty("PGDATABASE"), environment.getProperty("DB_NAME"), "minimarketplace");
            String sslMode = firstNonBlank(environment.getProperty("DB_SSL_MODE"), "prefer");
            url = "jdbc:postgresql://" + host + ":" + port + "/" + database + "?sslmode=" + sslMode;
            urlSource = "PG*/DB* variables (with defaults)";
        }

        if (!StringUtils.hasText(username)) {
            username = environment.getProperty("spring.datasource.username");
        }

        if (!StringUtils.hasText(password)) {
            password = environment.getProperty("spring.datasource.password");
        }

        HikariDataSource dataSource = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();

        dataSource.setJdbcUrl(url);

        if (url.contains("localhost:5432")) {
            log.warn("Datasource resolved to localhost:5432 (source: {}). Set Render Postgres env vars (PGHOST/PGPORT/PGDATABASE/PGUSER/PGPASSWORD) or SPRING_DATASOURCE_URL.", urlSource);
        } else {
            log.info("Datasource URL resolved from {}.", urlSource);
        }

        if (StringUtils.hasText(username)) {
            dataSource.setUsername(username);
        }

        if (StringUtils.hasText(password)) {
            dataSource.setPassword(password);
        }

        return dataSource;
    }

    private DatabaseUrlParts parseDatabaseUrl(String databaseUrl) {
        if (!StringUtils.hasText(databaseUrl)) {
            return null;
        }

        try {
            URI uri = new URI(databaseUrl);
            String scheme = uri.getScheme();
            if (!"postgres".equalsIgnoreCase(scheme) && !"postgresql".equalsIgnoreCase(scheme)) {
                return null;
            }

            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath();
            String database = StringUtils.hasText(path) ? path.substring(1) : "minimarketplace";
            String query = uri.getQuery();

            String userInfo = uri.getUserInfo();
            String parsedUsername = null;
            String parsedPassword = null;

            if (StringUtils.hasText(userInfo)) {
                String[] credentials = userInfo.split(":", 2);
                parsedUsername = credentials[0];
                if (credentials.length > 1) {
                    parsedPassword = credentials[1];
                }
            }

            String jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + database;
            if (StringUtils.hasText(query)) {
                jdbcUrl += "?" + query;
            }

            return new DatabaseUrlParts(jdbcUrl, parsedUsername, parsedPassword);
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private record DatabaseUrlParts(String jdbcUrl, String username, String password) {
    }
}
