package br.com.alura.ecommerce.dto;

import br.com.alura.ecommerce.entity.ItemPedido;

import java.math.BigDecimal;

public record RespostaItemPedido(
        Long produtoId,
        String nomeProduto,
        int quantidade,
        BigDecimal precoUnitario) {

    public static RespostaItemPedido de(ItemPedido item) {
        return new RespostaItemPedido(
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario());
    }
}
