package br.com.alura.ecommerce.dto;

import br.com.alura.ecommerce.entity.Produto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.lang.Nullable;

import java.math.BigDecimal;

public record RequisicaoProduto(
        @NotBlank String nome,
        @Nullable String descricao,
        @Positive BigDecimal preco) {

    public Produto paraEntidade() {
        return new Produto(nome, descricao, preco);
    }
}