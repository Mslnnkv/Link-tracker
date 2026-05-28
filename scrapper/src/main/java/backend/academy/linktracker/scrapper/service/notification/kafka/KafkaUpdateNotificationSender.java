package backend.academy.linktracker.scrapper.service.notification.kafka;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.service.notification.UpdateNotificationSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "KAFKA", matchIfMissing = true)
public class KafkaUpdateNotificationSender implements UpdateNotificationSender {

    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final ApplicationConfig applicationConfig;

    @Override
    public void sendUpdate(LinkUpdate update) {
        String topic = applicationConfig.kafka().topic();
        String key = Long.toString(update.id());

        kafkaTemplate.send(topic, key, update).whenComplete((result, exception) -> {
            if (exception == null) {
                log.info("Link update sent to Kafka. topic={}, key={}", topic, key);
            } else {
                log.error("Failed to send link update to Kafka. topic={}, key={}", topic, key, exception);
            }
        });
    }
}
