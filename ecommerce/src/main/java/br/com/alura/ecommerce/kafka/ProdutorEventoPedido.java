package br.com.alura.ecommerce.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProdutorEventoPedido {

    private static final Logger logger = LoggerFactory.getLogger(ProdutorEventoPedido.class);

    private static final String TOPICO = "pedido-criado";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProdutorEventoPedido(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicarPedidoCriado(EventoPedidoCriado evento) {
        logger.info("evento=kafka_publicar_pedido_criado_inicio pedidoId={} topico={}", evento.pedidoId(), TOPICO);
        kafkaTemplate.send(TOPICO, evento.pedidoId().toString(), evento)
                .whenComplete((resultado, erro) -> {
                    if (erro != null) {
                        logger.error("evento=kafka_publicar_pedido_criado_erro pedidoId={} mensagem={}",
                                evento.pedidoId(), erro.getMessage(), erro);
                        return;
                    }
                    logger.info("evento=kafka_publicar_pedido_criado_sucesso pedidoId={} particao={} offset={}",
                            evento.pedidoId(),
                            resultado.getRecordMetadata().partition(),
                            resultado.getRecordMetadata().offset());
                });
    }
}
