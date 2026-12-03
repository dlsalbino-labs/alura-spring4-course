package br.com.alura.ecommerce.controller;

import br.com.alura.ecommerce.entity.Produto;
import br.com.alura.ecommerce.exception.ProdutoNaoEncontradoException;
import br.com.alura.ecommerce.exception.TratadorExcecoesController;
import br.com.alura.ecommerce.service.ProdutoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest({ProdutoController.class, TratadorExcecoesController.class})
@WithMockUser
@DisplayName("Controller: ProdutoController (API /produtos)")
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService service;

    @Test
    @DisplayName("POST /produtos deve retornar 201 quando dados validos")
    void deveCriarProdutoComDadosValidos() throws Exception {
        var salvo = new Produto("Notebook", "Dell", new BigDecimal("3000.00"));
        when(service.criar(any(Produto.class))).thenReturn(salvo);

        var json = "{\"nome\":\"Notebook\",\"descricao\":\"Dell\",\"preco\":3000.00}";

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Notebook"));
    }

    @Test
    @DisplayName("POST /produtos deve retornar 400 quando nome e vazio")
    void deveRetornar400QuandoNomeVazio() throws Exception {
        var json = "{\"nome\":\"\",\"descricao\":\"Dell\",\"preco\":3000.00}";

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /produtos deve retornar 400 quando preco e negativo")
    void deveRetornar400QuandoPrecoNegativo() throws Exception {
        var json = "{\"nome\":\"Mouse\",\"descricao\":\"Logitech\",\"preco\":-10.00}";

        mockMvc.perform(post("/api/v1/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /produtos deve retornar lista de produtos")
    void deveListarProdutos() throws Exception {
        var p1 = new Produto("Mouse", "Logitech", new BigDecimal("150.00"));
        var p2 = new Produto("Teclado", "Razer", new BigDecimal("500.00"));
        when(service.listarTodos()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/v1/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("GET /produtos/{id} deve retornar 200 quando produto existe")
    void deveBuscarProdutoPorId() throws Exception {
        var produto = new Produto("Monitor", "LG", new BigDecimal("1200.00"));
        when(service.buscarPorId(1L)).thenReturn(produto);

        mockMvc.perform(get("/api/v1/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Monitor"));
    }

    @Test
    @DisplayName("GET /produtos/{id} deve retornar 404 quando produto nao existe")
    void deveRetornar404QuandoProdutoNaoExiste() throws Exception {
        doThrow(new ProdutoNaoEncontradoException("Produto não encontrado: 999"))
                .when(service).buscarPorId(999L);

        mockMvc.perform(get("/api/v1/produtos/999"))
                .andExpect(status().isNotFound());
    }
}
