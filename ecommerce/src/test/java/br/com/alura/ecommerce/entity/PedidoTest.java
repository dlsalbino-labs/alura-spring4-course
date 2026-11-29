package br.com.alura.ecommerce.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Domínio: Pedido")
class PedidoTest {

    @Test
    @DisplayName("Deve calcular valor total corretamente ao adicionar itens")
    void deveCalcularValorTotalAoAdicionarItens() {
        var cliente = new Cliente("João", "joao@email.com");
        var pedido = new Pedido(cliente);

        var produto1 = new Produto("Notebook", "Dell", new BigDecimal("3000.00"));
        var produto2 = new Produto("Mouse", "Logitech", new BigDecimal("150.00"));

        pedido.adicionarItem(produto1, 2);
        pedido.adicionarItem(produto2, 3);

        // 3000*2 + 150*3 = 6000 + 450 = 6450
        assertThat(pedido.getValorTotal()).isEqualByComparingTo(new BigDecimal("6450.00"));
    }

    @Test
    @DisplayName("Deve ter valor total zero quando não há itens")
    void deveTerValorTotalZeroSemItens() {
        var cliente = new Cliente("Maria", "maria@email.com");
        var pedido = new Pedido(cliente);

        assertThat(pedido.getValorTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(pedido.getItens()).isEmpty();
    }

    @Test
    @DisplayName("Deve associar cliente corretamente")
    void deveAssociarClienteCorretamente() {
        var cliente = new Cliente("Carlos", "carlos@email.com");
        var pedido = new Pedido(cliente);

        assertThat(pedido.getCliente()).isSameAs(cliente);
    }

    @Test
    @DisplayName("Deve manter ordem de itens adicionados")
    void deveManterOrdemDeItensAdicionados() {
        var cliente = new Cliente("Ana", "ana@email.com");
        var pedido = new Pedido(cliente);

        var produto1 = new Produto("A", "desc", BigDecimal.TEN);
        var produto2 = new Produto("B", "desc", BigDecimal.TEN);

        pedido.adicionarItem(produto1, 1);
        pedido.adicionarItem(produto2, 1);

        assertThat(pedido.getItens()).hasSize(2);
        assertThat(pedido.getItens().get(0).getProduto().getNome()).isEqualTo("A");
        assertThat(pedido.getItens().get(1).getProduto().getNome()).isEqualTo("B");
    }
}