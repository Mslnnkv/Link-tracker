package backend.academy.linktracker.scrapper.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationConfig(
        DatabaseAccessType accessType,
        Stackoverflow stackoverflow,
        Github github,
        Bot bot,
        Scheduler scheduler,
        Notification notification,
        Kafka kafka) {
    public enum DatabaseAccessType {
        SQL,
        ORM
    }

    public enum NotificationTransport {
        HTTP,
        KAFKA
    }

    public record Stackoverflow(String key, String accessToken) {}

    public record Github(String token) {}

    public record Bot(String baseUrl) {}

    public record Scheduler(long intervalMs, Duration checkDelay, int batchSize, int threads) {}

    public record Notification(NotificationTransport transport) {}

    public record Kafka(String topic) {}
}
