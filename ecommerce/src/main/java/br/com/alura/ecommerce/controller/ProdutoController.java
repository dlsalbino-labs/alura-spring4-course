package br.com.alura.ecommerce.controller;

import br.com.alura.ecommerce.dto.RequisicaoProduto;
import br.com.alura.ecommerce.dto.RespostaProduto;
import br.com.alura.ecommerce.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/produtos")
@Tag(name = "Produtos", description = "Operacoes de catalogo de produtos")
public class ProdutoController {

    private static final Logger logger = LoggerFactory.getLogger(ProdutoController.class);

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Criar produto", description = "Cadastra um novo produto no catalogo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto criado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = String.class)))
    })
    public ResponseEntity<RespostaProduto> criar(@Valid @RequestBody RequisicaoProduto requisicao) {
        logger.info("evento=produto_criar_inicio nome={}", requisicao.nome());
        var produto = requisicao.paraEntidade();
        var salvo = service.criar(produto);
        logger.info("evento=produto_criar_sucesso produtoId={} nome={}", salvo.getId(), salvo.getNome());
        return ResponseEntity.created(URI.create("/api/v1/produtos/" + salvo.getId())).body(RespostaProduto.de(salvo));
    }

    @GetMapping
    @Operation(summary = "Listar produtos", description = "Retorna todos os produtos do catalogo")
    @ApiResponse(responseCode = "200", description = "Lista de produtos")
    public ResponseEntity<List<RespostaProduto>> listar() {
        logger.info("evento=produto_listar_inicio");
        var produtos = service.listarTodos();
        logger.info("evento=produto_listar_sucesso total={}", produtos.size());
        return ResponseEntity.ok(produtos.stream().map(RespostaProduto::de).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por id", description = "Retorna um produto pelo identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto encontrado"),
            @ApiResponse(responseCode = "404", description = "Produto nao encontrado", content = @Content(schema = @Schema(implementation = String.class)))
    })
    public ResponseEntity<RespostaProduto> buscarPorId(
            @Parameter(description = "Identificador do produto", required = true) @PathVariable Long id) {
        logger.info("evento=produto_buscar_inicio produtoId={}", id);
        var produto = service.buscarPorId(id);
        logger.info("evento=produto_buscar_sucesso produtoId={}", id);
        return ResponseEntity.ok(RespostaProduto.de(produto));
    }
}