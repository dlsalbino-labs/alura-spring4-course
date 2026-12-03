package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Produto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Repository: TodosProdutos (H2)")
class TodosProdutosTest {

    @Autowired
    private TodosProdutos repositorio;

    @Test
    @DisplayName("Deve salvar e buscar produto por ID")
    void deveSalvarEBuscarProduto() {
        var produto = new Produto("Notebook", "Dell", new BigDecimal("3000.00"));
        var salvo = repositorio.save(produto);

        assertThat(salvo.getId()).isNotNull();
        assertThat(repositorio.findById(salvo.getId())).isPresent();
    }

    @Test
    @DisplayName("Deve listar todos os produtos")
    void deveListarTodos() {
        repositorio.save(new Produto("A", "desc", BigDecimal.TEN));
        repositorio.save(new Produto("B", "desc", BigDecimal.TEN));

        var produtos = repositorio.findAll();
        assertThat(produtos).hasSize(2);
    }

    @Test
    @DisplayName("Deve retornar vazio ao buscar ID inexistente")
    void deveRetornarVazioQuandoIdInexistente() {
        assertThat(repositorio.findById(99999L)).isEmpty();
    }
}