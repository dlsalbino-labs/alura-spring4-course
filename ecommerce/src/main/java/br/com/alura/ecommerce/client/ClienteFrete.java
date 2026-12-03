package br.com.alura.ecommerce.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class ClienteFrete {

    private static final Logger logger = LoggerFactory.getLogger(ClienteFrete.class);
    private static final BigDecimal FRETE_PADRAO = new BigDecimal("20.00");

    private final RestClient restClient;
    private final String urlBase;

    public ClienteFrete(RestClient restClient,
                        @Value("${integracao.frete.url:http://localhost:8082}") String urlBase) {
        this.restClient = restClient;
        this.urlBase = urlBase;
    }

    @CircuitBreaker(name = "frete", fallbackMethod = "obterCotacaoFreteFallback")
    public BigDecimal obterCotacaoFrete(String emailCliente) {
        var url = urlBase + "/api/v1/cotacao?cliente=" + emailCliente;
        logger.info("evento=frete_chamada_inicio cliente={} endpoint={}", emailCliente, url);
        var cotacao = restClient
                .get()
                .uri(url)
                .retrieve()
                .body(BigDecimal.class);
        logger.info("evento=frete_chamada_sucesso cliente={} cotacao={}", emailCliente, cotacao);
        return cotacao;
    }

    public BigDecimal obterCotacaoFreteFallback(String emailCliente, CallNotPermittedException e) {
        logger.warn("Circuit breaker ABERTO para servico de frete. Retornando valor padrao para {}", emailCliente);
        return FRETE_PADRAO;
    }

    public BigDecimal obterCotacaoFreteFallback(String emailCliente, Exception e) {
        logger.warn("Erro ao chamar servico de frete para {}. Retornando valor padrao: {}", emailCliente, e.getMessage());
        return FRETE_PADRAO;
    }
}
