package backend.academy.linktracker.scrapper.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationConfig(
    Stackoverflow stackoverflow,
    Github github
) {
    public record Stackoverflow(
        String key,
        String accessToken
    ) {
    }

    public record Github(
        String token
    ) {
    }
}
