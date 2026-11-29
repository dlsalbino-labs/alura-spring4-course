package br.com.alura.ecommerce.testcontainers;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Configuração compartilhada do container PostgreSQL para testes de integração.
 */
public final class PostgresContainerConfig {

    private PostgresContainerConfig() {
    }

    private static class Holder {
        @SuppressWarnings("resource")
        static final PostgreSQLContainer<?> INSTANCE = createContainer();

        private static PostgreSQLContainer<?> createContainer() {
            var container = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:16-alpine"))
                    .withDatabaseName("order_management_test")
                    .withUsername("test")
                    .withPassword("test")
                    .withReuse(true);
            container.start();
            return container;
        }
    }

    public static PostgreSQLContainer<?> getPostgres() {
        return Holder.INSTANCE;
    }

    public static void registrarPropriedades(DynamicPropertyRegistry registry) {
        var postgres = getPostgres();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}