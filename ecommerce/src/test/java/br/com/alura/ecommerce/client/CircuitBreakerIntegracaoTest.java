package br.com.alura.ecommerce.client;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = {
        "integracao.frete.url=http://localhost:18090",
        "integracao.precificacao.url=http://localhost:18091",
        "resilience4j.circuitbreaker.instances.frete.sliding-window-size=3",
        "resilience4j.circuitbreaker.instances.frete.failure-rate-threshold=50",
        "resilience4j.circuitbreaker.instances.frete.minimum-number-of-calls=2",
        "resilience4j.circuitbreaker.instances.frete.wait-duration-in-open-state=500ms",
        "resilience4j.circuitbreaker.instances.frete.permitted-number-of-calls-in-half-open-state=1",
        "resilience4j.circuitbreaker.instances.precificacao.sliding-window-size=3",
        "resilience4j.circuitbreaker.instances.precificacao.failure-rate-threshold=50",
        "resilience4j.circuitbreaker.instances.precificacao.minimum-number-of-calls=2",
        "resilience4j.circuitbreaker.instances.precificacao.wait-duration-in-open-state=500ms",
        "resilience4j.circuitbreaker.instances.precificacao.permitted-number-of-calls-in-half-open-state=1"
})
@DisplayName("Circuit Breaker: Integrações com serviços externos")
class CircuitBreakerIntegracaoTest {

    @TestConfiguration
    static class WireMockTestConfig {

        @Bean(initMethod = "start", destroyMethod = "stop")
        public WireMockServer freteWireMockServer() {
            return new WireMockServer(wireMockConfig().port(18090));
        }

        @Bean(initMethod = "start", destroyMethod = "stop")
        public WireMockServer precificacaoWireMockServer() {
            return new WireMockServer(wireMockConfig().port(18091));
        }
    }

    @Autowired
    private ClienteFrete clienteFrete;

    @Autowired
    private IntegracaoPrecificacaoService integracaoPrecificacao;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    @Qualifier("freteWireMockServer")
    private WireMockServer freteWireMock;

    @Autowired
    @Qualifier("precificacaoWireMockServer")
    private WireMockServer precificacaoWireMock;

    @BeforeEach
    void resetarEstado() {
        freteWireMock.resetAll();
        precificacaoWireMock.resetAll();
        WireMock.configureFor("localhost", 8090);

        circuitBreakerRegistry.circuitBreaker("frete").reset();
        circuitBreakerRegistry.circuitBreaker("precificacao").reset();
    }

    // === Testes do Circuit Breaker do Frete ===

    @Test
    @DisplayName("Frete: deve retornar cotação quando serviço está disponível")
    void frete_deveRetornarCotacaoComSucesso() {
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .withQueryParam("cliente", WireMock.equalTo("joao@email.com"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("25.50")));

        var frete = clienteFrete.obterCotacaoFrete("joao@email.com");

        assertThat(frete).isEqualByComparingTo(new BigDecimal("25.50"));
        assertThat(circuitBreakerRegistry.circuitBreaker("frete").getState())
                .isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    @DisplayName("Frete: deve acionar fallback quando serviço retorna erro 500")
    void frete_deveAcionarFallbackQuandoServicoFalha(CapturedOutput output) {
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        var frete = clienteFrete.obterCotacaoFrete("erro@email.com");

        assertThat(frete).isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(output.getOut()).contains("\"logger_name\":\"br.com.alura.ecommerce.client.ClienteFrete\"");
        assertThat(output.getOut()).contains("Erro ao chamar servico de frete para");
    }

    @Test
    @DisplayName("Frete: deve abrir circuit breaker após múltiplas falhas")
    void frete_deveAbrirCircuitBreakerAposMultiplasFalhas() {
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        // sliding-window-size=3, failure-rate-threshold=50, minimum-number-of-calls=2
        // Após 2 falhas em 2 chamadas (100% > 50%), o circuit deve abrir
        clienteFrete.obterCotacaoFrete("erro1@email.com");
        clienteFrete.obterCotacaoFrete("erro2@email.com");

        assertThat(circuitBreakerRegistry.circuitBreaker("frete").getState())
                .isEqualTo(CircuitBreaker.State.OPEN);
    }

    @Test
    @DisplayName("Frete: deve retornar fallback quando circuit breaker está aberto")
    void frete_deveRetornarFallbackQuandoCircuitBreakerAberto() {
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        // Abrir o circuit
        clienteFrete.obterCotacaoFrete("erro1@email.com");
        clienteFrete.obterCotacaoFrete("erro2@email.com");
        assertThat(circuitBreakerRegistry.circuitBreaker("frete").getState())
                .isEqualTo(CircuitBreaker.State.OPEN);

        // Próxima chamada deve ir direto para o fallback sem atingir o servidor
        var frete = clienteFrete.obterCotacaoFrete("qualquer@email.com");
        assertThat(frete).isEqualByComparingTo(new BigDecimal("20.00"));

        // Verificar que nenhuma requisição adicional foi feita ao servidor
        freteWireMock.verify(2, WireMock.getRequestedFor(WireMock.urlPathMatching("/api/v1/cotacao")));
    }

    @Test
    @DisplayName("Frete: deve fechar circuit breaker após recuperação do serviço")
    void frete_deveFecharCircuitBreakerAposRecuperacao() throws InterruptedException {
        var cb = circuitBreakerRegistry.circuitBreaker("frete");

        // Abrir o circuit com falhas
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse().withStatus(500)));
        clienteFrete.obterCotacaoFrete("erro1@email.com");
        clienteFrete.obterCotacaoFrete("erro2@email.com");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Aguardar wait-duration (500ms)
        Thread.sleep(600);

        // Configurar resposta de sucesso
        freteWireMock.resetAll();
        freteWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/cotacao"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("25.50")));

        // No estado half-open, 1 chamada permitida. Se sucesso, circuit fecha
        var frete = clienteFrete.obterCotacaoFrete("joao@email.com");
        assertThat(frete).isEqualByComparingTo(new BigDecimal("25.50"));
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    // === Testes do Circuit Breaker da Precificação ===

    @Test
    @DisplayName("Precificação: deve retornar ajuste quando serviço está disponível")
    void precificacao_deveRetornarAjusteComSucesso() {
        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .withQueryParam("cliente", WireMock.equalTo("joao@email.com"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("0.95")));

        var ajuste = integracaoPrecificacao.obterAjustePreco("joao@email.com");

        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("0.95"));
        assertThat(circuitBreakerRegistry.circuitBreaker("precificacao").getState())
                .isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    @DisplayName("Precificação: deve acionar fallback quando serviço retorna erro 500")
    void precificacao_deveAcionarFallbackQuandoServicoFalha(CapturedOutput output) {
        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        var ajuste = integracaoPrecificacao.obterAjustePreco("erro@email.com");

        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("1.00"));
        assertThat(output.getOut())
                .contains("\"logger_name\":\"br.com.alura.ecommerce.client.IntegracaoPrecificacaoService\"");
        assertThat(output.getOut()).contains("Erro ao chamar servico de precificacao para");
    }

    @Test
    @DisplayName("Precificação: deve abrir circuit breaker após múltiplas falhas")
    void precificacao_deveAbrirCircuitBreakerAposMultiplasFalhas() {
        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        integracaoPrecificacao.obterAjustePreco("erro1@email.com");
        integracaoPrecificacao.obterAjustePreco("erro2@email.com");

        assertThat(circuitBreakerRegistry.circuitBreaker("precificacao").getState())
                .isEqualTo(CircuitBreaker.State.OPEN);
    }

    @Test
    @DisplayName("Precificação: deve retornar fallback quando circuit breaker está aberto")
    void precificacao_deveRetornarFallbackQuandoCircuitBreakerAberto() {
        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        integracaoPrecificacao.obterAjustePreco("erro1@email.com");
        integracaoPrecificacao.obterAjustePreco("erro2@email.com");
        assertThat(circuitBreakerRegistry.circuitBreaker("precificacao").getState())
                .isEqualTo(CircuitBreaker.State.OPEN);

        var ajuste = integracaoPrecificacao.obterAjustePreco("qualquer@email.com");
        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("1.00"));

        precificacaoWireMock.verify(2,
                WireMock.getRequestedFor(WireMock.urlPathMatching("/api/v1/ajuste")));
    }

    @Test
    @DisplayName("Precificação: deve fechar circuit breaker após recuperação do serviço")
    void precificacao_deveFecharCircuitBreakerAposRecuperacao() throws InterruptedException {
        var cb = circuitBreakerRegistry.circuitBreaker("precificacao");

        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse().withStatus(500)));
        integracaoPrecificacao.obterAjustePreco("erro1@email.com");
        integracaoPrecificacao.obterAjustePreco("erro2@email.com");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        Thread.sleep(600);

        precificacaoWireMock.resetAll();
        precificacaoWireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/api/v1/ajuste"))
                .willReturn(WireMock.aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("0.95")));

        var ajuste = integracaoPrecificacao.obterAjustePreco("joao@email.com");
        assertThat(ajuste).isEqualByComparingTo(new BigDecimal("0.95"));
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }
}