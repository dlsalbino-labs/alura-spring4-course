package br.com.alura.ecommerce.config;

import br.com.alura.ecommerce.client.ClientePrecificacao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ConfiguracaoRestClient {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public ClientePrecificacao clientePrecificacao(
            RestClient.Builder construtorRestClient,
            @Value("${integracao.precificacao.url:http://localhost:8081}") String urlBase) {
        var restClient = construtorRestClient.baseUrl(urlBase).build();
        var adaptador = RestClientAdapter.create(restClient);
        var fabrica = HttpServiceProxyFactory
                .builderFor(adaptador)
                .build();
        return fabrica.createClient(ClientePrecificacao.class);
    }
}