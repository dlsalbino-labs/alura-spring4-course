package br.com.alura.ecommerce.service;

import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.kafka.EventoPedidoCriado;
import br.com.alura.ecommerce.kafka.ProdutorEventoPedido;
import br.com.alura.ecommerce.repository.TodosClientes;
import br.com.alura.ecommerce.repository.TodosPedidos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PedidoService {

    private static final Logger logger = LoggerFactory.getLogger(PedidoService.class);

    private final TodosPedidos repositorio;
    private final TodosClientes repositorioCliente;
    private final ProdutoService produtoService;
    private final ProdutorEventoPedido produtorEvento;

    public PedidoService(TodosPedidos repositorio,
                         TodosClientes repositorioCliente,
                         ProdutoService produtoService,
                         ProdutorEventoPedido produtorEvento) {
        this.repositorio = repositorio;
        this.repositorioCliente = repositorioCliente;
        this.produtoService = produtoService;
        this.produtorEvento = produtorEvento;
    }

    @Transactional
    public Pedido criar(Long clienteId, List<Long> produtoIds, List<Integer> quantidades) {
        logger.info("evento=pedido_service_criar_inicio clienteId={} itens={}", clienteId, produtoIds.size());

        var cliente = repositorioCliente.findById(clienteId)
                .orElseThrow(() -> {
                    logger.warn("evento=pedido_service_cliente_nao_encontrado clienteId={}", clienteId);
                    return new IllegalArgumentException("Cliente não encontrado: " + clienteId);
                });

        var pedido = new Pedido(cliente);

        for (int i = 0; i < produtoIds.size(); i++) {
            var produto = produtoService.buscarPorId(produtoIds.get(i));
            pedido.adicionarItem(produto, quantidades.get(i));
        }

        repositorio.save(pedido);
        logger.info("evento=pedido_service_salvo pedidoId={} valorTotal={}", pedido.getId(), pedido.getValorTotal());

        var evento = new EventoPedidoCriado(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getValorTotal(),
                null,
                "1.0.0",
                Instant.now());

        logger.info("evento=pedido_service_publicar_evento pedidoId={} versaoSchema={}",
                evento.pedidoId(), evento.versaoSchema());
        produtorEvento.publicarPedidoCriado(evento);

        logger.info("evento=pedido_service_criar_sucesso pedidoId={}", pedido.getId());

        return pedido;
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long id) {
        logger.info("evento=pedido_service_buscar_inicio pedidoId={}", id);
        return repositorio.findById(id)
                .orElseThrow(() -> {
                    logger.warn("evento=pedido_service_nao_encontrado pedidoId={}", id);
                    return new IllegalArgumentException("Pedido não encontrado: " + id);
                });
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(Long clienteId) {
        logger.info("evento=pedido_service_listar_por_cliente clienteId={}", clienteId);
        return repositorio.findByClienteId(clienteId);
    }
}