package backend.academy.linktracker.scrapper.service.update;

import java.time.Instant;

public record LinkChange(
    String source,
    String title,
    String username,
    Instant createdAt,
    String preview
) {}
