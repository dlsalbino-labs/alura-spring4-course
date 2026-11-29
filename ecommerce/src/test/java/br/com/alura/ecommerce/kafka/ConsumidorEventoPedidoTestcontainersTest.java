package br.com.alura.ecommerce.kafka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.KafkaTemplate;

import br.com.alura.ecommerce.testcontainers.AbstractIntegrationTest;

import java.math.BigDecimal;
import java.time.Instant;

import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;
import static java.util.concurrent.TimeUnit.SECONDS;

@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Consumidor Kafka com Testcontainers (Kafka real via Docker)")
class ConsumidorEventoPedidoTestcontainersTest extends AbstractIntegrationTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ProdutorEventoPedido produtor;

    @Test
    @DisplayName("Deve consumir evento de pedido criado via Kafka real (Testcontainers)")
    void deveConsumirEventoViaKafkaReal(CapturedOutput output) {
        var evento = new EventoPedidoCriado(
                10L,
                3L,
                new BigDecimal("250.00"),
                "BRL",
                "1.0.0",
                Instant.now());

        produtor.publicarPedidoCriado(evento);

        await().atMost(15, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_inicio");
            assertThat(logs).contains("pedidoId=10");
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado |");
            assertThat(logs).contains("clienteId=3");
            assertThat(logs).contains("valorTotal=250.00");
            assertThat(logs).contains("versaoSchema=1.0.0");
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado_sucesso");
            assertThat(logs).contains("pedidoId=10");
        });
    }

    @Test
    @DisplayName("Deve processar múltiplos eventos em sequência via Kafka real")
    void deveProcessarMultiplosEventosEmSequencia(CapturedOutput output) {
        var evento1 = new EventoPedidoCriado(
                20L, 1L, new BigDecimal("100.00"), null, "1.0.0", Instant.now());
        var evento2 = new EventoPedidoCriado(
                21L, 2L, new BigDecimal("200.00"), null, "1.0.0", Instant.now());
        var evento3 = new EventoPedidoCriado(
                22L, 3L, new BigDecimal("300.00"), null, "1.0.0", Instant.now());

        produtor.publicarPedidoCriado(evento1);
        produtor.publicarPedidoCriado(evento2);
        produtor.publicarPedidoCriado(evento3);

        await().atMost(15, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("pedidoId=20");
            assertThat(logs).contains("pedidoId=21");
            assertThat(logs).contains("pedidoId=22");
            // Verifica que todos foram processados com sucesso
            int count = 0;
            String logStr = logs;
            while (logStr.contains("evento=kafka_consumir_pedido_criado_sucesso")) {
                count++;
                logStr = logStr.substring(
                        logStr.indexOf("evento=kafka_consumir_pedido_criado_sucesso") + 1);
            }
            assertThat(count).isGreaterThanOrEqualTo(3);
        });
    }

    @Test
    @DisplayName("Não deve crashar consumidor com JSON malformado via Kafka real")
    void naoDeveCrasharComJsonMalformadoViaKafkaReal(CapturedOutput output) {
        String jsonMalformado = """
                {"pedidoId":1,"clienteId":1,"valorTotal":"INVALIDO","cotacaoFrete":null,"versaoSchema":"1.0.0","criadoEm":"2026-01-01T00:00:00Z"}
                """;
        kafkaTemplate.send("pedido-criado", jsonMalformado);

        await().atMost(15, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("DeserializationException");
        });

        // Envia mensagem válida para provar que o consumidor continua funcionando
        var eventoValido = new EventoPedidoCriado(
                99L, 5L, new BigDecimal("50.00"), null, "1.0.0", Instant.now());
        produtor.publicarPedidoCriado(eventoValido);

        await().atMost(15, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado_sucesso");
            assertThat(logs).contains("pedidoId=99");
        });
    }
}