package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.properties.KafkaNotificationProperties;
import jakarta.validation.ConstraintViolationException;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class BotKafkaConfig {

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, LinkUpdate> linkUpdateKafkaListenerContainerFactory(
            ConsumerFactory<String, LinkUpdate> consumerFactory, DefaultErrorHandler linkUpdateErrorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, LinkUpdate> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(linkUpdateErrorHandler);

        return factory;
    }

    @Bean
    public DefaultErrorHandler linkUpdateErrorHandler(
            KafkaTemplate<Object, Object> kafkaTemplate, KafkaNotificationProperties properties) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate, (record, exception) -> new TopicPartition(properties.getDlqTopic(), record.partition()));

        long maxRetries = Math.max(properties.getRetryAttempts() - 1L, 0L);
        FixedBackOff backOff = new FixedBackOff(properties.getRetryBackoff().toMillis(), maxRetries);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.addNotRetryableExceptions(
                DeserializationException.class, MessageConversionException.class, ConstraintViolationException.class);

        return errorHandler;
    }
}
