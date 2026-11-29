package br.com.alura.ecommerce.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ConsumidorEventoPedido {

    private static final Logger log = LoggerFactory.getLogger(ConsumidorEventoPedido.class);

    @KafkaListener(
            topics = "pedido-criado",
            groupId = "ecommerce-pedido-group"
    )
    public void consumir(EventoPedidoCriado evento) {
        log.info("evento=kafka_consumir_pedido_criado | " +
                        "pedidoId={} | clienteId={} | valorTotal={} | versaoSchema={} | criadoEm={}",
                evento.pedidoId(),
                evento.clienteId(),
                evento.valorTotal(),
                evento.versaoSchema(),
                evento.criadoEm());

        processarEvento(evento);

        log.info("evento=kafka_consumir_pedido_criado_sucesso | pedidoId={}", evento.pedidoId());
    }

    private void processarEvento(EventoPedidoCriado evento) {
        log.debug("evento=kafka_processar_pedido_criado | pedidoId={} | processamento=logico",
                evento.pedidoId());
    }
}
