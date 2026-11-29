package br.com.alura.ecommerce.security;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Integracao: JWT real com WireMock simulando Keycloak")
class JwtKeycloakIntegracaoTest {

        @Autowired
        private MockMvc mockMvc;

        private static WireMockServer keycloakMock;
        private static RSAKey rsaKey;
        private static String issuerUrl;

        @BeforeAll
        static void setUp() throws Exception {
                rsaKey = gerarChaveRSA();
                keycloakMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
                keycloakMock.start();

                int port = keycloakMock.port();
                issuerUrl = "http://localhost:" + port + "/realms/ecommerce";

                var openidConfig = "{\"issuer\":\"" + issuerUrl + "\","
                                + "\"jwks_uri\":\"" + issuerUrl + "/protocol/openid-connect/certs\"}";

                keycloakMock.stubFor(WireMock
                                .get(WireMock.urlEqualTo("/realms/ecommerce/.well-known/openid-configuration"))
                                .willReturn(WireMock.okJson(openidConfig)));

                var jwkSet = new JWKSet(rsaKey.toPublicJWK()).toString();
                keycloakMock.stubFor(WireMock
                                .get(WireMock.urlEqualTo("/realms/ecommerce/protocol/openid-connect/certs"))
                                .willReturn(WireMock.okJson(jwkSet)));
        }

        @AfterAll
        static void tearDown() {
                if (keycloakMock != null) {
                        keycloakMock.stop();
                }
        }

        @DynamicPropertySource
        static void configurarIssuer(DynamicPropertyRegistry registry) {
                registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                                () -> issuerUrl);
        }

        @Test
        @DisplayName("GET /produtos sem token deve retornar 200 (endpoint publico)")
        void devePermitirProdutosSemToken() throws Exception {
                mockMvc.perform(get("/api/v1/produtos"))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("GET /pedidos sem token deve retornar 401")
        void deveRejeitarSemToken() throws Exception {
                mockMvc.perform(get("/api/v1/pedidos/1"))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("GET /pedidos com JWT real assinado deve passar da camada de seguranca")
        void deveAceitarJwtRealAssinado() throws Exception {
                var token = gerarJwtValido();

                mockMvc.perform(get("/api/v1/pedidos")
                                .header("Authorization", "Bearer " + token))
                                .andExpect(result -> {
                                        int status = result.getResponse().getStatus();
                                        if (status == 401 || status == 403) {
                                                throw new AssertionError(
                                                                "JWT valido nao deveria ser bloqueado, mas retornou "
                                                                                + status);
                                        }
                                });
        }

        @Test
        @DisplayName("GET /pedidos com JWT expirado deve retornar 401")
        void deveRejeitarJwtExpirado() throws Exception {
                var token = gerarJwtExpirado();

                mockMvc.perform(get("/api/v1/pedidos/1")
                                .header("Authorization", "Bearer " + token))
                                .andExpect(status().isUnauthorized());
        }

        private String gerarJwtValido() throws Exception {
                return gerarJwt(Instant.now().plusSeconds(300));
        }

        private String gerarJwtExpirado() throws Exception {
                return gerarJwt(Instant.now().minusSeconds(60));
        }

        private String gerarJwt(Instant expiracao) throws Exception {
                var privateKey = rsaKey.toRSAPrivateKey();

                var claims = new JWTClaimsSet.Builder()
                                .issuer(issuerUrl)
                                .subject("test-client")
                                .audience(List.of("account"))
                                .expirationTime(Date.from(expiracao))
                                .issueTime(Date.from(Instant.now()))
                                .jwtID(UUID.randomUUID().toString())
                                .build();

                var header = new JWSHeader.Builder(
                                JWSAlgorithm.RS256)
                                .keyID(rsaKey.getKeyID())
                                .build();

                var signedJWT = new SignedJWT(header, claims);
		var signer = new RSASSASigner(privateKey);
                signedJWT.sign(signer);

                return signedJWT.serialize();
        }

        private static RSAKey gerarChaveRSA() throws Exception {
                KeyPairGenerator gen = KeyPairGenerator
                                .getInstance("RSA");
                gen.initialize(2048);
                var keyPair = gen.generateKeyPair();

                return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                                .privateKey((RSAPrivateKey) keyPair.getPrivate())
                                .keyID(UUID.randomUUID().toString())
                                .build();
        }
}