package database;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, FlywayAutoConfiguration.class})
public class LocalDatabaseReset {
    public static void main(String[] args) {
        new SpringApplicationBuilder(LocalDatabaseReset.class).web(WebApplicationType.NONE).run(
                "--spring.profiles.active=local", "--spring.flyway.enabled=true",
                "--spring.flyway.clean-disabled=false", "--spring.flyway.target=latest").close();
    }

    @Bean
    FlywayMigrationStrategy resetLocalDatabase(DataSourceProperties datasource, FlywayProperties migrations) {
        String url = migrations.getUrl() != null ? migrations.getUrl() : datasource.determineUrl();
        requireLocalDatabase(url);
        return flyway -> {
            try (Connection connection = flyway.getConfiguration().getDataSource().getConnection()) {
                requireLocalDatabase(connection.getMetaData().getURL());
                if (Set.of("postgres", "template0", "template1").contains(connection.getCatalog())) {
                    throw new IllegalArgumentException("db-reset requires a local application database");
                }
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not verify the database for db-reset", ex);
            }
            flyway.clean();
            flyway.migrate();
        };
    }

    private static void requireLocalDatabase(String url) {
        if (!url.startsWith("jdbc:postgresql://")) {
            throw new IllegalArgumentException("db-reset requires an explicit local PostgreSQL URL");
        }
        URI target = URI.create(url.substring("jdbc:".length()));
        String host = target.getHost();
        if (host == null || !Set.of("localhost", "127.0.0.1", "[::1]").contains(host.toLowerCase(Locale.ROOT))
                || target.getPath().length() < 2) {
            throw new IllegalArgumentException("db-reset requires a local application database");
        }
    }
}

