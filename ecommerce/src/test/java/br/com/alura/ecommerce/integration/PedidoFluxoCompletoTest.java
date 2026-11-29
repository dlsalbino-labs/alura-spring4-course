package br.com.alura.ecommerce.integration;

import br.com.alura.ecommerce.entity.Cliente;
import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.repository.TodosClientes;
import br.com.alura.ecommerce.repository.TodosProdutos;
import br.com.alura.ecommerce.testcontainers.AbstractPostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Integração: Fluxo completo com Testcontainers (PostgreSQL)")
class PedidoFluxoCompletoTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TodosClientes todosClientes;
    @Autowired
    private TodosProdutos todosProdutos;

    @BeforeEach
    void prepararDados() {
        todosProdutos.deleteAll();
        todosClientes.deleteAll();
    }

    @Test
    @DisplayName("Deve persistir cliente e produto no PostgreSQL real (Testcontainers)")
    void devePersistirClienteEProdutoNoBancoReal() {
        var cliente = todosClientes.save(new Cliente("Maria", "maria@email.com"));
        var produto = todosProdutos.save(
                new Produto("Notebook Dell", "XPS 15", new BigDecimal("5500.00")));

        assertThat(cliente.getId()).isNotNull();
        assertThat(produto.getId()).isNotNull();

        assertThat(todosClientes.findAll()).hasSize(1);
        assertThat(todosProdutos.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("Deve calcular valor total corretamente ao persistir no PostgreSQL real")
    void deveCalcularValorTotalNoBancoReal() {
        var cliente = todosClientes.save(new Cliente("Carlos", "carlos@email.com"));
        var p1 = todosProdutos.save(new Produto("Mouse", "Logitech", new BigDecimal("150.00")));
        var p2 = todosProdutos.save(new Produto("Teclado", "Razer", new BigDecimal("500.00")));

        assertThat(todosProdutos.findAll()).hasSize(2);
        assertThat(todosClientes.findAll()).hasSize(1);

        var pedido = new Pedido(cliente);
        pedido.adicionarItem(p1, 2);
        pedido.adicionarItem(p2, 1);

        assertThat(pedido.getValorTotal()).isEqualByComparingTo(new BigDecimal("800.00"));
    }
}