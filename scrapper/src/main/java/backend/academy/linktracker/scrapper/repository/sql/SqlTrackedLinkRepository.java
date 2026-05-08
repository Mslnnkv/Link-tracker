package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "SQL", matchIfMissing = true)
public class SqlTrackedLinkRepository implements TrackedLinkRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findAll() {
        Map<Long, TrackedLink> trackedLinks = new LinkedHashMap<>();

        jdbcTemplate.query("""
                SELECT l.id, l.url, l.last_updated_at, c.chat_id
                FROM links l
                JOIN chats_links cl ON cl.link_id = l.id
                JOIN chats c ON c.id = cl.chat_id
                ORDER BY l.id, c.chat_id
                """, rs -> {
            long id = rs.getLong("id");
            TrackedLink trackedLink = trackedLinks.get(id);

            if (trackedLink == null) {
                trackedLink = new TrackedLink();
                trackedLink.setId(id);
                trackedLink.setUrl(rs.getString("url"));

                Timestamp lastUpdated = rs.getTimestamp("last_updated_at");
                if (lastUpdated != null) {
                    trackedLink.setLastUpdated(lastUpdated.toInstant());
                }

                trackedLinks.put(id, trackedLink);
            }

            trackedLink.getTgChatIds().add(rs.getLong("chat_id"));
        });

        return new ArrayList<>(trackedLinks.values());
    }

    @Override
    @Transactional
    public void updateTimestamps(long linkId, Instant checkedAt, Instant lastUpdatedAt) {
        jdbcTemplate.update(
                "UPDATE links SET checked_at = ?, last_updated_at = ? WHERE id = ?",
                Timestamp.from(checkedAt),
                lastUpdatedAt == null ? null : Timestamp.from(lastUpdatedAt),
                linkId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findBatchForUpdate(Instant checkedBefore, int limit) {
        Map<Long, TrackedLink> trackedLinks = new LinkedHashMap<>();

        jdbcTemplate.query(
                """
            SELECT l.id, l.url, l.last_updated_at, c.chat_id
            FROM (
                SELECT id, url, last_updated_at
                FROM links
                WHERE checked_at <= ?
                ORDER BY checked_at, id
                LIMIT ?
            ) l
            JOIN chats_links cl ON cl.link_id = l.id
            JOIN chats c ON c.id = cl.chat_id
            ORDER BY l.id, c.chat_id
            """,
                rs -> {
                    long id = rs.getLong("id");
                    TrackedLink trackedLink = trackedLinks.get(id);

                    if (trackedLink == null) {
                        trackedLink = new TrackedLink();
                        trackedLink.setId(id);
                        trackedLink.setUrl(rs.getString("url"));

                        Timestamp lastUpdated = rs.getTimestamp("last_updated_at");
                        if (lastUpdated != null) {
                            trackedLink.setLastUpdated(lastUpdated.toInstant());
                        }

                        trackedLinks.put(id, trackedLink);
                    }

                    trackedLink.getTgChatIds().add(rs.getLong("chat_id"));
                },
                Timestamp.from(checkedBefore),
                limit);

        return new ArrayList<>(trackedLinks.values());
    }
}
