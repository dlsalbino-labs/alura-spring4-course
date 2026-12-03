package br.com.alura.ecommerce.kafka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"pedido-criado"})
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("ErrorHandlingDeserializer: consumidor não crasha com JSON malformado")
class ErrorHandlingDeserializerTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ProdutorEventoPedido produtor;

    @Test
    @DisplayName("Deve logar erro de desserialização sem crashar o consumidor")
    void deveLogarErroDeDesserializacaoSemCrashar(CapturedOutput output) {
        // Envia JSON malformado (campo valorTotal como string em vez de número)
        String jsonMalformado = """
                {"pedidoId":1,"clienteId":1,"valorTotal":"INVALIDO","cotacaoFrete":null,"versaoSchema":"1.0.0","criadoEm":"2026-01-01T00:00:00Z"}
                """;
        kafkaTemplate.send("pedido-criado", jsonMalformado);

        await().atMost(10, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            // ErrorHandlingDeserializer deve logar o erro sem crashar
            assertThat(logs).contains("DeserializationException");
        });

        // Envia mensagem válida para provar que o consumidor continua funcionando
        var eventoValido = new EventoPedidoCriado(
                99L, 5L, new BigDecimal("50.00"), null, "1.0.0", java.time.Instant.now());
        produtor.publicarPedidoCriado(eventoValido);

        await().atMost(10, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            // Consumidor processou a mensagem válida após o erro
            assertThat(logs).contains("evento=kafka_consumir_pedido_criado_sucesso");
            assertThat(logs).contains("pedidoId=99");
        });
    }

    @Test
    @DisplayName("Deve logar erro quando payload não contém campos obrigatórios")
    void deveLogarErroQuandoPayloadIncompleto(CapturedOutput output) {
        // Envia JSON com campos faltando
        String jsonIncompleto = "{\"pedidoId\":1}";
        kafkaTemplate.send("pedido-criado", jsonIncompleto);

        await().atMost(10, SECONDS).untilAsserted(() -> {
            var logs = output.getOut();
            assertThat(logs).contains("DeserializationException");
        });
    }
}