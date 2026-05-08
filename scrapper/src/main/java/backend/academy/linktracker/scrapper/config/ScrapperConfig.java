package backend.academy.linktracker.scrapper.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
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
    public RestClient botRestClient(ApplicationConfig applicationConfig) {
        return RestClient.builder().baseUrl(applicationConfig.bot().baseUrl()).build();
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService scrapperExecutor(ApplicationConfig applicationConfig) {
        return Executors.newFixedThreadPool(applicationConfig.scheduler().threads());
    }
}
