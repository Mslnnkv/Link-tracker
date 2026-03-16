package backend.academy.linktracker.scrapper.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class ScrapperConfig {

    @Bean
    public RestClient githubRestClient(ApplicationConfig applicationConfig) {
        String token = applicationConfig.github().token();

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json");

        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        return builder.build();
    }

    @Bean
    public RestClient stackOverflowRestClient() {
        return RestClient.builder().baseUrl("https://api.stackexchange.com").build();
    }

    @Bean
    public RestClient botRestClient() {
        return RestClient.builder().baseUrl("http://localhost:8080").build();
    }
}
