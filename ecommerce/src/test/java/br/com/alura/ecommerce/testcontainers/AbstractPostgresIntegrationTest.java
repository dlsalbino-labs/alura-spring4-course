package br.com.alura.ecommerce.testcontainers;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@ActiveProfiles("integration")
@EnabledIfDockerAvailable
public abstract class AbstractPostgresIntegrationTest {

    @DynamicPropertySource
    static void configurarPropriedades(DynamicPropertyRegistry registry) {
        PostgresContainerConfig.registrarPropriedades(registry);
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
        registry.add("spring.autoconfigure.exclude",
                () -> "org.springframework.kafka.autoconfigure.KafkaAutoConfiguration");
    }
}