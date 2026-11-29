package br.com.alura.ecommerce.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Cliente HTTP: ClientePrecificacao (HTTP Interface) com WireMock")
class ClientePrecificacaoWireMockTest {

    private WireMockServer servidorWireMock;
    private ClientePrecificacao clientePrecificacao;

    @BeforeEach
    void iniciarWireMockEProxy() {
        servidorWireMock = new WireMockServer(wireMockConfig().dynamicPort());
        servidorWireMock.start();
        WireMock.configureFor("localhost", servidorWireMock.port());

        var restClient = RestClient.builder()
                .baseUrl("http://localhost:" + servidorWireMock.port())
                .build();

        var fabrica = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();

        clientePrecificacao = fabrica.createClient(ClientePrecificacao.class);
    }

    @AfterEach
    void pararWireMock() {
        servidorWireMock.stop();
    }

    @Test
    @DisplayName("Deve obter ajuste de preço com sucesso via HTTP Interface")
    void deveObterAjustePreco() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .withQueryParam("cliente", WireMock.equalTo("ana@email.com"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("1.15")));

        var ajuste = clientePrecificacao.obterAjustePreco("ana@email.com");

        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("1.15"));
    }

    @Test
    @DisplayName("Deve retornar ajuste zero quando serviço retorna 0")
    void deveRetornarAjusteZero() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("0.00")));

        var ajuste = clientePrecificacao.obterAjustePreco("novo@email.com");

        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("0.00"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando serviço de precificação está indisponível")
    void deveLancarExcecaoQuandoIndisponivel() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse().withStatus(503)));

        assertThatThrownBy(() -> clientePrecificacao.obterAjustePreco("indisponivel@email.com"))
                .isInstanceOf(RuntimeException.class);
    }
}