package br.com.alura.ecommerce.kafka;

import java.math.BigDecimal;
import java.time.Instant;

public record EventoPedidoCriado(
        Long pedidoId,
        Long clienteId,
        BigDecimal valorTotal,
        String cotacaoFrete,
        String versaoSchema,
        Instant criadoEm) {
}
