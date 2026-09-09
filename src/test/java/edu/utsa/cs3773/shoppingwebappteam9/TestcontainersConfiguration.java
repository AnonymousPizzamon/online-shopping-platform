package edu.utsa.cs3773.shoppingwebappteam9;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Starts a real PostgreSQL container for the test run and points the
 * application's DataSource at it.
 *
 * <p>{@code @ServiceConnection} is what removes the configuration work: Spring
 * Boot reads the container's generated host, port, database name, username and
 * password after it starts and supplies them as the datasource properties, so
 * no JDBC URL appears anywhere in the test sources. The container is a Spring
 * bean, so the context lifecycle starts it before the first test and stops it
 * after the last one.
 *
 * <p>The image tag is pinned to match compose.yaml. When one moves, move both.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:16");
    }
}
