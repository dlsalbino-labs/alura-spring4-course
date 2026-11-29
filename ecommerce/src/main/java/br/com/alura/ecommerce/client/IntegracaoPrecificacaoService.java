package br.com.alura.ecommerce.client;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class IntegracaoPrecificacaoService {

    private static final Logger logger = LoggerFactory.getLogger(IntegracaoPrecificacaoService.class);
    private static final BigDecimal AJUSTE_PADRAO = new BigDecimal("1.00");

    private final ClientePrecificacao clientePrecificacao;

    public IntegracaoPrecificacaoService(ClientePrecificacao clientePrecificacao) {
        this.clientePrecificacao = clientePrecificacao;
    }

    @CircuitBreaker(name = "precificacao", fallbackMethod = "obterAjustePrecoFallback")
    public BigDecimal obterAjustePreco(String emailCliente) {
        logger.info("evento=precificacao_chamada_inicio cliente={}", emailCliente);
        var ajuste = clientePrecificacao.obterAjustePreco(emailCliente);
        logger.info("evento=precificacao_chamada_sucesso cliente={} ajuste={}", emailCliente, ajuste);
        return ajuste;
    }

    public BigDecimal obterAjustePrecoFallback(String emailCliente, CallNotPermittedException e) {
        logger.warn("Circuit breaker ABERTO para servico de precificacao. Retornando valor padrao para {}",
                emailCliente);
        return AJUSTE_PADRAO;
    }

    public BigDecimal obterAjustePrecoFallback(String emailCliente, Exception e) {
        logger.warn("Erro ao chamar servico de precificacao para {}. Retornando valor padrao: {}", emailCliente,
                e.getMessage());
        return AJUSTE_PADRAO;
    }
}