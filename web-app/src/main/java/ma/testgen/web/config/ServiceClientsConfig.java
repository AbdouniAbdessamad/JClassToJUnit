package ma.testgen.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class ServiceClientsConfig {

    /** La génération par le LLM peut être longue : délai de lecture de 5 minutes. */
    @Bean
    public RestClient generatorClient(@Value("${services.generator.url}") String url) {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofMinutes(5));
        return RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    @Bean
    public RestClient historyClient(@Value("${services.history.url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }
}
