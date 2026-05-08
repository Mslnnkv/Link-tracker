package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import java.time.Instant;
import java.util.List;

public interface TrackedLinkRepository {

    List<TrackedLink> findAll();

    List<TrackedLink> findBatchForUpdate(Instant checkedBefore, int limit);

    void updateTimestamps(long linkId, Instant checkedAt, Instant lastUpdatedAt);
}
