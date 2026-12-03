package br.com.alura.ecommerce.security;

import br.com.alura.ecommerce.controller.PedidoController;
import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.service.PedidoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
@DisplayName("Security: ConfiguracaoSeguranca (OAuth2 / JWT)")
class ConfiguracaoSegurancaTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @Test
    @DisplayName("GET /pedidos sem token deve retornar 401 Unauthorized")
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get("/api/v1/pedidos/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /pedidos sem token deve retornar 401 ou 403 (nao autorizado)")
    void deveRetornar401Ou403NoPostSemToken() throws Exception {
        int status = mockMvc.perform(post("/api/v1/pedidos")
                        .contentType("application/json")
                        .content("{\"clienteId\":1,\"itens\":[]}"))
                .andReturn()
                .getResponse()
                .getStatus();
        if (status != 401 && status != 403) {
            throw new AssertionError("Esperado 401 ou 403, mas foi " + status);
        }
    }

    @Test
    @DisplayName("GET /pedidos com token JWT valido deve retornar 200 (autenticado)")
    void devePermitirAcessoComJwtValido() throws Exception {
        var pedidoMock = mock(Pedido.class, RETURNS_DEEP_STUBS);
        when(pedidoMock.getId()).thenReturn(1L);
        when(pedidoMock.getCliente().getId()).thenReturn(1L);
        when(pedidoMock.getItens()).thenReturn(java.util.List.of());
        when(pedidoService.buscarPorId(1L))
                .thenReturn(pedidoMock);

        mockMvc.perform(get("/api/v1/pedidos/1")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /pedidos com token JWT valido deve passar da camada de seguranca")
    void devePermitirPostComJwtValido() throws Exception {
        mockMvc.perform(post("/api/v1/pedidos")
                        .with(jwt())
                        .contentType("application/json")
                        .content("{\"clienteId\":1,\"itens\":[]}"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    if (status == 401 || status == 403) {
                        throw new AssertionError(
                                "Token valido nao deveria bloquear, mas retornou " + status);
                    }
                });
    }
}