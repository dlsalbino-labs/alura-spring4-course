package br.com.alura.servicoparceiro;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
        info = @Info(
                title = "Servico Parceiro API",
                version = "v1",
                description = "Mock de APIs para frete e precificacao",
                contact = @Contact(name = "Equipe Alura")
        )
)
@SpringBootApplication
public class ServicoParceiroApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServicoParceiroApplication.class, args);
    }
}
