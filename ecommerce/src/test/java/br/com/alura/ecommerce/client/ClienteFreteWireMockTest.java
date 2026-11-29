package br.com.alura.ecommerce.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Cliente HTTP: ClienteFrete com WireMock")
class ClienteFreteWireMockTest {

    private WireMockServer servidorWireMock;
    private ClienteFrete clienteFrete;

    @BeforeEach
    void iniciarWireMock() {
        servidorWireMock = new WireMockServer(wireMockConfig().port(18089));
        servidorWireMock.start();
        WireMock.configureFor("localhost", 18089);

        clienteFrete = new ClienteFrete(new RestTemplate(), "http://localhost:18089");
    }

    @AfterEach
    void pararWireMock() {
        servidorWireMock.stop();
    }

    @Test
    @DisplayName("Deve obter cotação de frete com sucesso via WireMock")
    void deveObterCotacaoFrete() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .withQueryParam("cliente", WireMock.equalTo("joao@email.com"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("25.50")));

        var frete = clienteFrete.obterCotacaoFrete("joao@email.com");

        assertThat(frete).isEqualByComparingTo(new BigDecimal("25.50"));

        servidorWireMock.verify(WireMock.getRequestedFor(WireMock.urlPathMatching("/api/v1/cotacao"))
                .withQueryParam("cliente", WireMock.equalTo("joao@email.com")));
    }

    @Test
    @DisplayName("Deve lidar com resposta de erro do serviço de frete")
    void deveLidarComErroDoServico() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse()
                        .withStatus(500)));

        assertThatThrownBy(() -> clienteFrete.obterCotacaoFrete("erro@email.com"))
                .isInstanceOf(org.springframework.web.client.HttpServerErrorException.class);
    }

    @Test
    @DisplayName("Deve verificar que o parâmetro email é enviado corretamente")
    void deveEnviarParametroEmailCorretamente() {
        servidorWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .withQueryParam("cliente", WireMock.equalTo("maria@teste.com"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("0.00")));

        clienteFrete.obterCotacaoFrete("maria@teste.com");

        servidorWireMock.verify(1, WireMock.getRequestedFor(WireMock.urlPathMatching("/api/v1/cotacao"))
                .withQueryParam("cliente", WireMock.equalTo("maria@teste.com")));
    }
}