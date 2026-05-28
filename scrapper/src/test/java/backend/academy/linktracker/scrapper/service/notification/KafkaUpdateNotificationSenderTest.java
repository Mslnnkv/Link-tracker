package backend.academy.linktracker.scrapper.service.notification;

import static backend.academy.linktracker.scrapper.config.ApplicationConfig.DatabaseAccessType.SQL;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.service.notification.kafka.KafkaUpdateNotificationSender;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaUpdateNotificationSenderTest {

    @Test
    void sendUpdatePublishesMessageToKafka() {
        KafkaTemplate<String, LinkUpdate> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaUpdateNotificationSender sender = new KafkaUpdateNotificationSender(kafkaTemplate, applicationConfig());

        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "updated", List.of(10L));

        when(kafkaTemplate.send("link-updates", "1", update)).thenReturn(CompletableFuture.completedFuture(null));

        sender.sendUpdate(update);

        verify(kafkaTemplate).send("link-updates", "1", update);
    }

    private ApplicationConfig applicationConfig() {
        return new ApplicationConfig(
                SQL,
                new ApplicationConfig.Stackoverflow("test-key", "test-token"),
                new ApplicationConfig.Github("test-token"),
                new ApplicationConfig.Bot("http://localhost:8080"),
                new ApplicationConfig.Scheduler(60_000L, Duration.ZERO, 100, 4),
                new ApplicationConfig.Notification(ApplicationConfig.NotificationTransport.KAFKA),
                new ApplicationConfig.Kafka("link-updates"));
    }
}
