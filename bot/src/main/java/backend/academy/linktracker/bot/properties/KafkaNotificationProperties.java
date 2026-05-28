package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.kafka")
public class KafkaNotificationProperties {

    @NotBlank
    private String topic = "link-updates";

    @NotBlank
    private String dlqTopic = "link-updates-dlq";

    @Min(1)
    private int retryAttempts = 3;

    @DurationUnit(ChronoUnit.MILLIS)
    private Duration retryBackoff = Duration.ofSeconds(1);
}
