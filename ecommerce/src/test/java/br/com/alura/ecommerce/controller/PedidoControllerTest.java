package br.com.alura.ecommerce.controller;

import br.com.alura.ecommerce.entity.Cliente;
import br.com.alura.ecommerce.entity.Pedido;
import br.com.alura.ecommerce.service.PedidoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
@DisplayName("Controller: PedidoController (API /pedidos)")
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService service;

    @Test
    @WithMockUser
    @DisplayName("GET /pedidos/{id} deve retornar 200 quando pedido existe")
    void deveBuscarPedidoPorId() throws Exception {
        var cliente = new Cliente("João", "joao@email.com");
        var pedido = new Pedido(cliente);
        when(service.buscarPorId(1L)).thenReturn(pedido);

        mockMvc.perform(get("/api/v1/pedidos/1"))
                .andExpect(status().isOk());
    }
}