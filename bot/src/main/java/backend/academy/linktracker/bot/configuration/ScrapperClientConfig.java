package backend.academy.linktracker.bot.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ScrapperClientConfig {
    // TODO вынести в yaml
    @Bean
    public RestClient restClient() {
        return RestClient.builder().baseUrl("http://localhost:8081").build();
    }
}
