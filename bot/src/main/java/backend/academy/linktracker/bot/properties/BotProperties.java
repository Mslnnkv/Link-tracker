package backend.academy.linktracker.bot.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@NoArgsConstructor
@Getter
@Setter
@ConfigurationProperties(prefix = "bot")
@Validated
public class BotProperties {

    @Valid
    @NotEmpty
    private List<Command> commands;

    @Valid
    private Messages messages;

    @NoArgsConstructor
    @Getter
    @Setter
    public static class Command {
        @NotEmpty
        private String command;

        @NotEmpty
        private String description;
    }

    @NoArgsConstructor
    @Getter
    @Setter
    public static class Messages {
        @NotEmpty
        private String start;

        @NotEmpty
        private String help;

        @NotEmpty
        private String unknown;
    }
}
