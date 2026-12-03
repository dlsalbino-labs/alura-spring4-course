package br.com.alura.ecommerce.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record RequisicaoPedido(
        @NotNull Long clienteId,
        @NotEmpty List<ItemPedidoRequisicao> itens) {

    public record ItemPedidoRequisicao(
            @NotNull Long produtoId,
            @Positive int quantidade) {
    }
}