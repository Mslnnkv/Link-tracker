package backend.academy.linktracker.bot.notification.kafka;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.notification.LinkUpdateHandler;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateKafkaConsumer {

    private final LinkUpdateHandler linkUpdateHandler;
    private final Validator validator;

    @KafkaListener(
            topics = "${app.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "linkUpdateKafkaListenerContainerFactory")
    public void consume(LinkUpdate update) {
        Set<ConstraintViolation<LinkUpdate>> violations = validator.validate(update);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        log.info("Received link update from Kafka. id={}, url={}", update.id(), update.url());
        linkUpdateHandler.handle(update);
    }
}
