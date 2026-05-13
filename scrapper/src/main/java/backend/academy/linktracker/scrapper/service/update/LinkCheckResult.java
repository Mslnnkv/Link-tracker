package backend.academy.linktracker.scrapper.service.update;

import java.time.Instant;
import java.util.List;

public record LinkCheckResult(Instant actualLastUpdated, List<LinkChange> changes) {}
