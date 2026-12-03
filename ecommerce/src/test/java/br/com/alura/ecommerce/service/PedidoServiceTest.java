package br.com.alura.ecommerce.service;

import br.com.alura.ecommerce.entity.Cliente;
import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.kafka.ProdutorEventoPedido;
import br.com.alura.ecommerce.repository.TodosClientes;
import br.com.alura.ecommerce.repository.TodosPedidos;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Service: PedidoService")
class PedidoServiceTest {

    @Mock
    private TodosPedidos repositorio;
    @Mock
    private TodosClientes repositorioCliente;
    @Mock
    private ProdutoService produtoService;
    @Mock
    private ProdutorEventoPedido produtorEvento;

    @InjectMocks
    private PedidoService service;

    @Test
    @DisplayName("Deve criar pedido com cliente e produtos válidos")
    void deveCriarPedidoComClienteEProdutosValidos() {
        var cliente = new Cliente("João", "joao@email.com");
        var produto = new Produto("Notebook", "Dell", new BigDecimal("3000.00"));

        when(repositorioCliente.findById(1L)).thenReturn(Optional.of(cliente));
        when(produtoService.buscarPorId(10L)).thenReturn(produto);
        when(repositorio.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        var resultado = service.criar(1L, List.of(10L), List.of(2));

        assertThat(resultado).isNotNull();
        assertThat(resultado.getItens()).hasSize(1);
        assertThat(resultado.getValorTotal()).isEqualByComparingTo(new BigDecimal("6000.00"));
        verify(produtorEvento).publicarPedidoCriado(any());
    }

    @Test
    @DisplayName("Deve lançar exceção quando cliente não existe")
    void deveLancarExcecaoQuandoClienteInexistente() {
        when(repositorioCliente.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(999L, List.of(1L), List.of(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cliente não encontrado");
        verify(produtorEvento, never()).publicarPedidoCriado(any());
    }

    @Test
    @DisplayName("Deve registrar log de warning quando cliente nao existe")
    void deveRegistrarLogQuandoClienteInexistente() {
        var logger = (Logger) LoggerFactory.getLogger(PedidoService.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);

        when(repositorioCliente.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.criar(999L, List.of(1L), List.of(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cliente não encontrado");

        assertThat(listAppender.list)
                .anySatisfy(event -> {
                    assertThat(event.getLevel()).isEqualTo(Level.WARN);
                    assertThat(event.getFormattedMessage()).contains("evento=pedido_service_cliente_nao_encontrado");
                });

        logger.detachAppender(listAppender);
    }

    @Test
    @DisplayName("Deve buscar pedido por ID quando existe")
    void deveBuscarPedidoPorIdQuandoExiste() {
        var cliente = new Cliente("Ana", "ana@email.com");
        var pedido = new Pedido(cliente);
        when(repositorio.findById(5L)).thenReturn(Optional.of(pedido));

        var resultado = service.buscarPorId(5L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getCliente().getNome()).isEqualTo("Ana");
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar pedido inexistente")
    void deveLancarExcecaoQuandoPedidoInexistente() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}