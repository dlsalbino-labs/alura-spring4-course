package br.com.alura.ecommerce.service;

import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.exception.ProdutoNaoEncontradoException;
import br.com.alura.ecommerce.repository.TodosProdutos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Service: ProdutoService")
class ProdutoServiceTest {

    @Mock
    private TodosProdutos repositorio;

    @InjectMocks
    private ProdutoService service;

    @Test
    @DisplayName("Deve criar produto e retornar entidade persistida")
    void deveCriarProduto() {
        var produto = new Produto("Notebook", "Dell", new BigDecimal("3000.00"));
        when(repositorio.save(produto)).thenReturn(produto);

        var resultado = service.criar(produto);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNome()).isEqualTo("Notebook");
        verify(repositorio).save(produto);
    }

    @Test
    @DisplayName("Deve listar todos os produtos")
    void deveListarTodos() {
        var p1 = new Produto("A", "desc", BigDecimal.TEN);
        var p2 = new Produto("B", "desc", BigDecimal.TEN);
        when(repositorio.findAll()).thenReturn(List.of(p1, p2));

        var resultado = service.listarTodos();

        assertThat(resultado).hasSize(2);
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("Deve buscar produto por ID quando existe")
    void deveBuscarPorIdQuandoExiste() {
        var produto = new Produto("Mouse", "Logitech", new BigDecimal("150.00"));
        when(repositorio.findById(1L)).thenReturn(Optional.of(produto));

        var resultado = service.buscarPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNome()).isEqualTo("Mouse");
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar produto inexistente")
    void deveLancarExcecaoQuandoProdutoInexistente() {
        when(repositorio.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(999L))
                .isInstanceOf(ProdutoNaoEncontradoException.class)
                .hasMessageContaining("Produto não encontrado");
    }
}