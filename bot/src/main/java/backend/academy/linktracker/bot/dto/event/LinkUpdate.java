package backend.academy.linktracker.bot.dto.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkUpdate(
        @Positive long id,
        @NotBlank @URL String url,
        @NotBlank String description,
        @NotEmpty List<@Positive Long> tgChatIds) {}
