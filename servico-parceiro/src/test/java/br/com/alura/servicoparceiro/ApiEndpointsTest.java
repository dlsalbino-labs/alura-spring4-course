package br.com.alura.servicoparceiro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRetornarCotacaoParaClienteConhecido() throws Exception {
        mockMvc.perform(get("/api/v1/cotacao").param("cliente", "joao@alura.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("25.50"));
    }

    @Test
    void deveRetornarCotacaoPadraoQuandoClienteNaoEstiverNaTabela() throws Exception {
        mockMvc.perform(get("/api/v1/cotacao").param("cliente", "novo@alura.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("20.00"));
    }

    @Test
    void deveRetornarBadRequestAoCotarFreteSemCliente() throws Exception {
        mockMvc.perform(get("/api/v1/cotacao"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("O parametro 'cliente' e obrigatorio"));
    }

    @Test
    void deveRetornarAjusteParaClienteConhecido() throws Exception {
        mockMvc.perform(get("/api/v1/ajuste").param("cliente", "maria@alura.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("0.90"));
    }

    @Test
    void deveRetornarAjustePadraoQuandoClienteNaoEstiverNaTabela() throws Exception {
        mockMvc.perform(get("/api/v1/ajuste").param("cliente", "novo@alura.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("1.00"));
    }

    @Test
    void deveRetornarBadRequestAoObterAjusteSemCliente() throws Exception {
        mockMvc.perform(get("/api/v1/ajuste"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("O parametro 'cliente' e obrigatorio"));
    }
}

