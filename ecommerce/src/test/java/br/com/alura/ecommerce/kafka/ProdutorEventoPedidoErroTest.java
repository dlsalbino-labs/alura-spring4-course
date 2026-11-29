package br.com.alura.ecommerce.kafka;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Produtor Kafka: cenário de erro no envio")
class ProdutorEventoPedidoErroTest {

    @Test
    @DisplayName("Deve logar erro quando envio ao Kafka falha")
    void deveLogarErroQuandoEnvioFalha(CapturedOutput output) {
        // Configura um KafkaTemplate mock que retorna um future com erro
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, Object> kafkaTemplateMock = mock(KafkaTemplate.class);

        CompletableFuture<SendResult<String, Object>> futureFalha = new CompletableFuture<>();
        futureFalha.completeExceptionally(
                new RuntimeException("Connection refused: localhost/127.0.0.1:9092"));

        when(kafkaTemplateMock.send(anyString(), anyString(), any()))
                .thenReturn(futureFalha);

        var produtor = new ProdutorEventoPedido(kafkaTemplateMock);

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
            assertThat(logs).contains("evento=kafka_publicar_pedido_criado_erro");
            assertThat(logs).contains("Connection refused");
        });
    }
}