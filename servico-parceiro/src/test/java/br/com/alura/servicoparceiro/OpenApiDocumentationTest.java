package br.com.alura.servicoparceiro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveExporDocumentacaoDasApisNoEndpointOpenApi() throws Exception {
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Servico Parceiro API"))
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.summary").value("Cotar frete para um cliente"))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.summary").value("Obter ajuste de precificacao por cliente"));
    }

    @Test
    void deveExporDetalhesDasAnotacoesNosControllers() throws Exception {
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.tags[0]").value("Frete"))
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.description").value("Retorna o valor do frete com base no e-mail do cliente."))
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.parameters[0].description").value("E-mail do cliente"))
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.responses['200'].description").value("Cotacao encontrada com sucesso"))
                .andExpect(jsonPath("$.paths['/api/v1/cotacao'].get.responses['400'].description").value("Parametro cliente ausente ou invalido"))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.tags[0]").value("Precificacao"))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.description").value("Retorna o fator de ajuste de preco com base no e-mail do cliente."))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.parameters[0].description").value("E-mail do cliente"))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.responses['200'].description").value("Ajuste encontrado com sucesso"))
                .andExpect(jsonPath("$.paths['/api/v1/ajuste'].get.responses['400'].description").value("Parametro cliente ausente ou invalido"));
    }

    @Test
    void deveExporSwaggerUi() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));
    }
}



