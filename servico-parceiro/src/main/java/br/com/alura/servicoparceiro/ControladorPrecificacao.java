package br.com.alura.servicoparceiro;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@Tag(name = "Precificacao", description = "API para ajuste de precificacao")
@RestController
public class ControladorPrecificacao {

        private static final Map<String, BigDecimal> TABELA_AJUSTE = Map.of(
                        "joao@alura.com", new BigDecimal("0.95"),
                        "maria@alura.com", new BigDecimal("0.90"),
                        "pedro@alura.com", new BigDecimal("1.10"));

        @Operation(summary = "Obter ajuste de precificacao por cliente", description = "Retorna o fator de ajuste de preco com base no e-mail do cliente.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Ajuste encontrado com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(type = "number", example = "0.95"))),
                        @ApiResponse(responseCode = "400", description = "Parametro cliente ausente ou invalido", content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"erro\":\"O parametro 'cliente' e obrigatorio\"}")))
        })
        @GetMapping("/api/v1/ajuste")
        public ResponseEntity<?> obterAjuste(
                        @Parameter(description = "E-mail do cliente", example = "maria@alura.com") @RequestParam(required = false) String cliente) {
                if (cliente == null || cliente.isBlank()) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("erro", "O parametro 'cliente' e obrigatorio"));
                }
                var ajuste = TABELA_AJUSTE.getOrDefault(cliente, new BigDecimal("1.00"));
                return ResponseEntity.ok(ajuste);
        }
}