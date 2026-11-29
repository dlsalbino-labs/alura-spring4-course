package br.com.alura.ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveExporDocumentacaoDasApisNoEndpointOpenApi() throws Exception {
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").exists())
                .andExpect(jsonPath("$.paths['/api/v1/produtos'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/produtos/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pedidos'].post").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pedidos/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/produtos'].get.summary").value("Listar produtos"))
                .andExpect(jsonPath("$.paths['/api/v1/produtos/{id}'].get.summary").value("Buscar produto por id"))
                .andExpect(jsonPath("$.paths['/api/v1/pedidos'].post.summary").value("Criar pedido"))
                .andExpect(jsonPath("$.paths['/api/v1/pedidos/{id}'].get.summary").value("Buscar pedido por id"))
                .andExpect(jsonPath("$.paths['/api/v1/produtos'].get.tags[0]").value("Produtos"))
                .andExpect(jsonPath("$.paths['/api/v1/pedidos'].post.tags[0]").value("Pedidos"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/v1/pedidos'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/pedidos/{id}'].get.security[0].bearerAuth").isArray());
    }

    @Test
    void deveExporSwaggerUi() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));
    }
}

