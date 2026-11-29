package br.com.alura.ecommerce.dto;

import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.entity.StatusPedido;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RespostaPedido(
        Long id,
        Long clienteId,
        StatusPedido status,
        BigDecimal valorTotal,
        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Sao_Paulo")
        Instant criadoEm,
        List<RespostaItemPedido> itens) {

    public static RespostaPedido de(Pedido pedido) {
        return new RespostaPedido(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getCriadoEm(),
                pedido.getItens().stream().map(RespostaItemPedido::de).toList());
    }
}
