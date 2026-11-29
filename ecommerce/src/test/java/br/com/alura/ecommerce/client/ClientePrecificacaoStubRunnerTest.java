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
@DisplayName("Cliente HTTP: ClientePrecificacao com Spring Cloud Contract Stub Runner")
class ClientePrecificacaoStubRunnerTest {

    @Autowired
    private ClientePrecificacao clientePrecificacao;

    @Test
    @DisplayName("Deve retornar fator de ajuste de 0.95 para o Joao")
    void deveRetornarAjustePrecoParaJoao() {
        var ajuste = clientePrecificacao.obterAjustePreco("joao@alura.com");

        assertThat(ajuste).isEqualByComparingTo("0.95");
    }

    @Test
    @DisplayName("Deve retornar fator de ajuste de 0.90 para a Maria")
    void deveRetornarAjustePrecoParaMaria() {
        var ajuste = clientePrecificacao.obterAjustePreco("maria@alura.com");

        assertThat(ajuste).isEqualByComparingTo("0.90");
    }

    @Test
    @DisplayName("Deve retornar fator de ajuste de 1.10 para o Pedro")
    void deveRetornarAjustePrecoParaPedro() {
        var ajuste = clientePrecificacao.obterAjustePreco("pedro@alura.com");

        assertThat(ajuste).isEqualByComparingTo("1.10");
    }
}