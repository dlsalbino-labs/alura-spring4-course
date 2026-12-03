package br.com.alura.ecommerce.kafka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"pedido-criado"})
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Integração Kafka: produtor + consumidor com @EmbeddedKafka")
class ConsumidorEventoPedidoEmbeddedKafkaTest {

    @Autowired
    private ProdutorEventoPedido produtor;

    @Test
    @DisplayName("Deve publicar evento, consumir e logar fluxo completo")
    void devePublicarEventoEConsumirComSucesso(CapturedOutput output) {
        var evento = new EventoPedidoCriado(
                42L,
                7L,
                new BigDecimal("299.90"),
                null,
                "1.0.0",
                Instant.now());

        produtor.publicarPedidoCriado(evento);

        await().atMost(10, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();

            // --- Lado do produtor ---
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_inicio");
            assertThat(logs).contains("pedidoId=42");
            assertThat(logs).contains("topico=pedido-criado");
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_sucesso");
            assertThat(logs).contains("particao=0");

            // --- Lado do consumidor ---
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado |");
            assertThat(logs).contains("clienteId=7");
            assertThat(logs).contains("valorTotal=299.90");
            assertThat(logs).contains("versaoSchema=1.0.0");
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado_sucesso");
            assertThat(logs).contains("pedidoId=42");
        });
    }
}