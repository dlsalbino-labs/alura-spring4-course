package br.com.alura.ecommerce.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("stubrunner")
@AutoConfigureStubRunner(ids = "br.com.alura:servico-parceiro:+:stubs")
@DisplayName("Cliente HTTP: ClienteFrete com Spring Cloud Contract Stub Runner")
class ClienteFreteStubRunnerTest {

    @Autowired
    private ClienteFrete clienteFrete;

    @Test
    @DisplayName("Deve retornar cotacao de frete de R$ 25.50 para o Joao")
    void deveRetornarCotacaoFreteParaJoao() {
        var frete = clienteFrete.obterCotacaoFrete("joao@alura.com");

        assertThat(frete).isEqualByComparingTo("25.50");
    }

    @Test
    @DisplayName("Deve retornar cotacao de frete de R$ 15.00 para a Maria")
    void deveRetornarCotacaoFreteParaMaria() {
        var frete = clienteFrete.obterCotacaoFrete("maria@alura.com");

        assertThat(frete).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Deve retornar cotacao de frete de R$ 35.00 para o Pedro")
    void deveRetornarCotacaoFreteParaPedro() {
        var frete = clienteFrete.obterCotacaoFrete("pedro@alura.com");

        assertThat(frete).isEqualByComparingTo("35.00");
    }
}