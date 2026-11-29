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

@Tag(name = "Frete", description = "API para cotacao de frete")
@RestController
public class ControladorFrete {

        private static final Map<String, BigDecimal> TABELA_FRETE = Map.of(
                        "joao@alura.com", new BigDecimal("25.50"),
                        "maria@alura.com", new BigDecimal("15.00"),
                        "pedro@alura.com", new BigDecimal("35.00"));

        @Operation(summary = "Cotar frete para um cliente", description = "Retorna o valor do frete com base no e-mail do cliente.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Cotacao encontrada com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(type = "number", example = "25.50"))),
                        @ApiResponse(responseCode = "400", description = "Parametro cliente ausente ou invalido", content = @Content(mediaType = "application/json", schema = @Schema(example = "{\"erro\":\"O parametro 'cliente' e obrigatorio\"}")))
        })
        @GetMapping("/api/v1/cotacao")
        public ResponseEntity<?> cotarFrete(
                        @Parameter(description = "E-mail do cliente", example = "joao@alura.com") @RequestParam(required = false) String cliente) {
                if (cliente == null || cliente.isBlank()) {
                        return ResponseEntity.badRequest()
                                        .body(Map.of("erro", "O parametro 'cliente' e obrigatorio"));
                }
                var frete = TABELA_FRETE.getOrDefault(cliente, new BigDecimal("20.00"));
                return ResponseEntity.ok(frete);
        }
}