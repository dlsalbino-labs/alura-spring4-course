package br.com.alura.ecommerce.client;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.math.BigDecimal;

/**
 * HTTP Interface Client (Spring 6.1+) — substituto nativo do Feign.
 * O proxy é criado via HttpServiceProxyFactory na classe de configuração.
 */
@HttpExchange
public interface ClientePrecificacao {

    @GetExchange("/api/v1/ajuste")
    BigDecimal obterAjustePreco(@RequestParam("cliente") String emailCliente);
}