package br.com.alura.ecommerce.controller;

import br.com.alura.ecommerce.dto.RequisicaoPedido;
import br.com.alura.ecommerce.dto.RespostaPedido;
import br.com.alura.ecommerce.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Operacoes de criacao e consulta de pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

        private static final Logger logger = LoggerFactory.getLogger(PedidoController.class);

        private final PedidoService service;

        public PedidoController(PedidoService service) {
                this.service = service;
        }

        @PostMapping
        @Operation(summary = "Criar pedido", description = "Cria um novo pedido para um cliente")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Pedido criado"),
                        @ApiResponse(responseCode = "400", description = "Requisicao invalida", content = @Content(schema = @Schema(implementation = String.class))),
                        @ApiResponse(responseCode = "401", description = "Nao autenticado", content = @Content(schema = @Schema(implementation = String.class)))
        })
        public ResponseEntity<RespostaPedido> criar(@Valid @RequestBody RequisicaoPedido requisicao) {
                logger.info("evento=pedido_criar_inicio clienteId={} itens={}", requisicao.clienteId(),
                                requisicao.itens().size());
                var produtoIds = requisicao.itens().stream()
                                .map(RequisicaoPedido.ItemPedidoRequisicao::produtoId)
                                .toList();
                var quantidades = requisicao.itens().stream()
                                .map(RequisicaoPedido.ItemPedidoRequisicao::quantidade)
                                .toList();

                var pedido = service.criar(requisicao.clienteId(), produtoIds, quantidades);
                logger.info("evento=pedido_criar_sucesso pedidoId={} valorTotal={}", pedido.getId(),
                                pedido.getValorTotal());
                return ResponseEntity.created(URI.create("/api/v1/pedidos/" + pedido.getId()))
                                .body(RespostaPedido.de(pedido));
        }

        @GetMapping("/{id}")
        @Operation(summary = "Buscar pedido por id", description = "Retorna um pedido pelo identificador")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
                        @ApiResponse(responseCode = "401", description = "Nao autenticado", content = @Content(schema = @Schema(implementation = String.class))),
                        @ApiResponse(responseCode = "404", description = "Pedido nao encontrado", content = @Content(schema = @Schema(implementation = String.class)))
        })
        public ResponseEntity<RespostaPedido> buscarPorId(
                        @Parameter(description = "Identificador do pedido", required = true) @PathVariable Long id) {
                logger.info("evento=pedido_buscar_inicio pedidoId={}", id);
                var pedido = service.buscarPorId(id);
                logger.info("evento=pedido_buscar_sucesso pedidoId={}", pedido.getId());
                return ResponseEntity.ok(RespostaPedido.de(pedido));
        }
}