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
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "SQL", matchIfMissing = true)
public class SqlTrackedLinkRepository implements TrackedLinkRepository {

    private static final String FIND_ALL_SQL = """
            SELECT l.id, l.url, l.last_updated_at, c.chat_id
            FROM links l
            JOIN chats_links cl ON cl.link_id = l.id
            JOIN chats c ON c.id = cl.chat_id
            ORDER BY l.id, c.chat_id
            """;

    private static final String FIND_BATCH_FOR_UPDATE_SQL = """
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
            """;

    private static final RowMapper<TrackedLinkRow> TRACKED_LINK_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp lastUpdated = rs.getTimestamp("last_updated_at");

        return new TrackedLinkRow(
                rs.getLong("id"),
                rs.getString("url"),
                lastUpdated == null ? null : lastUpdated.toInstant(),
                rs.getLong("chat_id"));
    };

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findAll() {
        List<TrackedLinkRow> rows = jdbcTemplate.query(FIND_ALL_SQL, TRACKED_LINK_ROW_MAPPER);
        return toTrackedLinks(rows);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackedLink> findBatchForUpdate(Instant checkedBefore, int limit) {
        List<TrackedLinkRow> rows = jdbcTemplate.query(
                FIND_BATCH_FOR_UPDATE_SQL, TRACKED_LINK_ROW_MAPPER, Timestamp.from(checkedBefore), limit);

        return toTrackedLinks(rows);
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

    private List<TrackedLink> toTrackedLinks(List<TrackedLinkRow> rows) {
        Map<Long, TrackedLink> trackedLinks = new LinkedHashMap<>();

        for (TrackedLinkRow row : rows) {
            TrackedLink trackedLink = trackedLinks.computeIfAbsent(row.id(), ignored -> {
                TrackedLink link = new TrackedLink();
                link.setId(row.id());
                link.setUrl(row.url());
                link.setLastUpdated(row.lastUpdated());
                return link;
            });

            trackedLink.getTgChatIds().add(row.chatId());
        }

        return new ArrayList<>(trackedLinks.values());
    }

    private record TrackedLinkRow(long id, String url, Instant lastUpdated, long chatId) {}
}
