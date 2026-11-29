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

import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;
import static java.util.concurrent.TimeUnit.SECONDS;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"pedido-criado"})
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Produtor Kafka com @EmbeddedKafka (alternativa leve)")
class ProdutorEventoPedidoEmbeddedKafkaTest {

    @Autowired
    private ProdutorEventoPedido produtor;

    @Test
    @DisplayName("Deve publicar evento e logar sucesso com particao e offset")
    void devePublicarEventoELogarSucesso(CapturedOutput output) {
        var evento = new EventoPedidoCriado(
                1L,
                1L,
                new BigDecimal("150.00"),
                null,
                "1.0.0",
                Instant.now());

        produtor.publicarPedidoCriado(evento);

        await().atMost(5, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_inicio");
            assertThat(logs).contains("pedidoId=1");
            assertThat(logs).contains("topico=pedido-criado");
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_sucesso");
            assertThat(logs).contains("particao=0");
            assertThat(logs).contains("offset=");
        });
    }
}