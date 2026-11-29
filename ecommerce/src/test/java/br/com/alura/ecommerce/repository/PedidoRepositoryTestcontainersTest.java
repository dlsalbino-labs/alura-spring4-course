package br.com.alura.ecommerce.repository;

import br.com.alura.ecommerce.entity.Cliente;
import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.entity.StatusPedido;
import br.com.alura.ecommerce.testcontainers.AbstractPostgresIntegrationTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Repository: TodosPedidos com PostgreSQL real (Testcontainers)")
@Transactional
class PedidoRepositoryTestcontainersTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TodosPedidos todosPedidos;
    @Autowired
    private TodosClientes todosClientes;
    @Autowired
    private TodosProdutos todosProdutos;

    @BeforeEach
    void limparBase() {
        todosPedidos.deleteAll();
        todosProdutos.deleteAll();
        todosClientes.deleteAll();
    }

    @Test
    @DisplayName("Deve persistir pedido com cascade de itens no PostgreSQL real")
    void devePersistirPedidoComCascadeNoPostgreSQL() {
        var cliente = todosClientes.save(new Cliente("Rodrigo", "rodrigo@email.com"));
        var produto = todosProdutos.save(
                new Produto("MacBook Pro", "Apple M4", new BigDecimal("15000.00")));

        var pedido = new Pedido(cliente);
        pedido.adicionarItem(produto, 3);

        var salvo = todosPedidos.save(pedido);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getValorTotal()).isEqualByComparingTo(new BigDecimal("45000.00"));
        assertThat(salvo.getStatus()).isEqualTo(StatusPedido.CRIADO);

        var recuperado = todosPedidos.findById(salvo.getId()).orElseThrow();
        assertThat(recuperado.getItens()).hasSize(1);
        assertThat(recuperado.getCliente().getNome()).isEqualTo("Rodrigo");
    }

    @Test
    @DisplayName("Deve persistir multiplos pedidos e listar todos")
    void devePersistirMultiplosPedidosNoPostgreSQL() {
        var c1 = todosClientes.save(new Cliente("Alice", "alice@email.com"));
        var c2 = todosClientes.save(new Cliente("Bob", "bob@email.com"));
        var produto = todosProdutos.save(
                new Produto("Cadeira Gamer", "DXRacer", new BigDecimal("1200.00")));

        var p1 = new Pedido(c1);
        p1.adicionarItem(produto, 1);
        var p2 = new Pedido(c2);
        p2.adicionarItem(produto, 2);

        todosPedidos.save(p1);
        todosPedidos.save(p2);

        var pedidos = todosPedidos.findAll();
        assertThat(pedidos).hasSize(2);
    }

    @Test
    @DisplayName("Deve remover pedido e seus itens (orphan removal) no PostgreSQL")
    void deveRemoverPedidoEItensNoPostgreSQL() {
        var cliente = todosClientes.save(new Cliente("Teste", "teste@email.com"));
        var produto = todosProdutos.save(new Produto("Monitor", "LG", new BigDecimal("2000.00")));

        var pedido = new Pedido(cliente);
        pedido.adicionarItem(produto, 1);
        var salvo = todosPedidos.save(pedido);

        todosPedidos.delete(salvo);

        assertThat(todosPedidos.findById(salvo.getId())).isEmpty();
    }
}
