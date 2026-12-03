package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Cliente;
import br.com.alura.ecommerce.entity.Pedido;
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
@DisplayName("Repository: TodosPedidos + TodosClientes (H2)")
class PedidoRepositoryTest {

    @Autowired
    private TodosPedidos repositorioPedidos;
    @Autowired
    private TodosClientes repositorioClientes;
    @Autowired
    private TodosProdutos repositorioProdutos;

    @Test
    @DisplayName("Deve salvar pedido com cliente e itens")
    void deveSalvarPedidoComClienteEItens() {
        var cliente = repositorioClientes.save(new Cliente("João", "joao@email.com"));
        var produto = repositorioProdutos.save(new Produto("Notebook", "Dell", new BigDecimal("3000.00")));

        var pedido = new Pedido(cliente);
        pedido.adicionarItem(produto, 2);
        var salvo = repositorioPedidos.save(pedido);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getValorTotal()).isEqualByComparingTo(new BigDecimal("6000.00"));
    }

    @Test
    @DisplayName("Deve buscar pedido por ID")
    void deveBuscarPedidoPorId() {
        var cliente = repositorioClientes.save(new Cliente("Ana", "ana@email.com"));
        var pedido = repositorioPedidos.save(new Pedido(cliente));

        assertThat(repositorioPedidos.findById(pedido.getId())).isPresent();
    }
}