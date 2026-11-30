package br.edu.ifsul.d20codex.integration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class DndApiConfig {
    @Bean
    RestClient dndRestClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        return builder.baseUrl("https://www.dnd5eapi.co/api/2014")
                .requestFactory(requestFactory).build();
    }
}
