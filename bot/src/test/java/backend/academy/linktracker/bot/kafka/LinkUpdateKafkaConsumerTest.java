package backend.academy.linktracker.bot.kafka;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.notification.LinkUpdateHandler;
import backend.academy.linktracker.bot.notification.kafka.LinkUpdateKafkaConsumer;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkUpdateKafkaConsumerTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void consumeValidUpdateDelegatesToHandler() {
        LinkUpdateHandler handler = mock(LinkUpdateHandler.class);
        LinkUpdateKafkaConsumer consumer = new LinkUpdateKafkaConsumer(handler, validator);

        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "updated", List.of(10L));

        consumer.consume(update);

        verify(handler).handle(update);
    }

    @Test
    void consumeInvalidUpdateThrowsValidationException() {
        LinkUpdateHandler handler = mock(LinkUpdateHandler.class);
        LinkUpdateKafkaConsumer consumer = new LinkUpdateKafkaConsumer(handler, validator);

        LinkUpdate update = new LinkUpdate(1L, "", "updated", List.of(10L));

        assertThrows(ConstraintViolationException.class, () -> consumer.consume(update));
    }
}
