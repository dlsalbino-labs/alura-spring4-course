package br.com.alura.ecommerce.logging;

import br.com.alura.ecommerce.controller.ProdutoController;
import br.com.alura.ecommerce.repository.TodosProdutos;
import br.com.alura.ecommerce.service.ProdutoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
@Import(ProdutoService.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Logging: formato JSON")
class JsonLoggingFormatTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodosProdutos repositorio;

    @Test
    @DisplayName("Deve gerar logs JSON para controller e service")
    void deveGerarLogsJsonParaControllerEService(CapturedOutput output) throws Exception {
        when(repositorio.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/produtos"))
                .andExpect(status().isOk());

        var logs = output.getOut();

        assertThat(logs).contains("\"app\":\"ecommerce\"");
        assertThat(logs).contains("\"logger_name\":\"br.com.alura.ecommerce.controller.ProdutoController\"");
        assertThat(logs).contains("\"logger_name\":\"br.com.alura.ecommerce.service.ProdutoService\"");
        assertThat(logs).contains("evento=produto_listar_inicio");
        assertThat(logs).contains("evento=produto_service_listar");
    }
}