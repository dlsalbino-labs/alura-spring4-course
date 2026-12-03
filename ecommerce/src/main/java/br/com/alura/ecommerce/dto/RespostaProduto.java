package br.com.alura.ecommerce.dto;

import br.com.alura.ecommerce.entity.Produto;

import java.math.BigDecimal;

public record RespostaProduto(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco) {

    public static RespostaProduto de(Produto produto) {
        return new RespostaProduto(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco());
    }
}
