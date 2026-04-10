package backend.academy.linktracker.scrapper.service.sql;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;
import backend.academy.linktracker.scrapper.service.LinkResolver;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "access-type", havingValue = "SQL", matchIfMissing = true)
public class SqlLinkService implements LinkService {

    private final JdbcTemplate jdbcTemplate;
    private final LinkResolver linkResolver;

    @Override
    @Transactional
    public void addChat(long id) {
        if (chatExists(id)) {
            throw new ChatAlreadyExistException();
        }

        jdbcTemplate.update("INSERT INTO chats (chat_id) VALUES (?)", id);
        log.atInfo()
                .setMessage("Chat saved.")
                .addKeyValue("event", "chat_saved")
                .addKeyValue("chat_id", id)
                .log();
    }

    @Override
    @Transactional
    public void removeChat(long id) {
        if (!chatExists(id)) {
            throw new ChatNotExistException();
        }

        jdbcTemplate.update("DELETE FROM chats WHERE chat_id = ?", id);
        deleteOrphanLinks();
        log.atInfo()
                .setMessage("Chat removed.")
                .addKeyValue("event", "chat_removed")
                .addKeyValue("chat_id", id)
                .log();
    }

    @Override
    @Transactional(readOnly = true)
    public ListLinksResponse getLinks(long chatId) {
        if (!chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        List<SubscriptionRow> subscriptions = jdbcTemplate.query(
                """
                SELECT cl.id AS chat_link_id, l.id AS link_id, l.url
                FROM chats_links cl
                JOIN chats c ON c.id = cl.chat_id
                JOIN links l ON l.id = cl.link_id
                WHERE c.chat_id = ?
                ORDER BY cl.id
                """,
                (rs, rowNum) ->
                        new SubscriptionRow(rs.getLong("chat_link_id"), rs.getLong("link_id"), rs.getString("url")),
                chatId);

        Map<Long, List<String>> tagsByChatLinkId = loadTagsByChatId(chatId);
        List<LinkResponse> links = subscriptions.stream()
                .map(subscription -> new LinkResponse(
                        subscription.linkId(),
                        subscription.url(),
                        tagsByChatLinkId.getOrDefault(subscription.chatLinkId(), List.of())))
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    @Override
    @Transactional
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        Long internalChatId = findInternalChatId(chatId);
        if (internalChatId == null) {
            throw new ChatNotExistException();
        }

        if (subscriptionExists(chatId, request.link())) {
            throw new LinkAlreadyTrackedException();
        }

        LinkRecord linkRecord = findLinkByUrl(request.link());
        if (linkRecord == null) {
            Long linkId = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO links (link_type, url, checked_at, last_updated_at, status)
                    VALUES (?, ?, NOW(), NULL, ?)
                    RETURNING id
                    """,
                    Long.class,
                    linkResolver.resolveLinkType(request.link()),
                    request.link(),
                    linkResolver.activeStatus());
            linkRecord = new LinkRecord(linkId, request.link());
        }

        Long chatLinkId = jdbcTemplate.queryForObject(
                "INSERT INTO chats_links (chat_id, link_id) VALUES (?, ?) RETURNING id",
                Long.class,
                internalChatId,
                linkRecord.id());

        List<String> tags = normalizeTags(request.tags());
        for (String tag : tags) {
            jdbcTemplate.update("INSERT INTO chat_link_tags (chat_link_id, tag) VALUES (?, ?)", chatLinkId, tag);
        }

        log.atInfo()
                .setMessage("Link saved.")
                .addKeyValue("event", "link_saved")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link_id", linkRecord.id())
                .addKeyValue("url", linkRecord.url())
                .log();
        return new LinkResponse(linkRecord.id(), linkRecord.url(), tags);
    }

    @Override
    @Transactional
    public LinkResponse removeLink(long chatId, String link) {
        if (!chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        SubscriptionRow subscription = findSubscription(chatId, link);
        if (subscription == null) {
            throw new LinkNotFoundException();
        }

        List<String> tags = loadTagsByChatLinkId(subscription.chatLinkId());
        jdbcTemplate.update("DELETE FROM chats_links WHERE id = ?", subscription.chatLinkId());
        jdbcTemplate.update("""
                DELETE FROM links
                WHERE id = ?
                  AND NOT EXISTS (
                      SELECT 1 FROM chats_links WHERE link_id = ?
                  )
                """, subscription.linkId(), subscription.linkId());

        log.atInfo()
                .setMessage("Link removed.")
                .addKeyValue("event", "link_removed")
                .addKeyValue("chat_id", chatId)
                .addKeyValue("link_id", subscription.linkId())
                .addKeyValue("url", subscription.url())
                .log();
        return new LinkResponse(subscription.linkId(), subscription.url(), tags);
    }

    private boolean chatExists(long chatId) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM chats WHERE chat_id = ?)", Boolean.class, chatId);
        return Boolean.TRUE.equals(exists);
    }

    private Long findInternalChatId(long chatId) {
        try {
            return jdbcTemplate.queryForObject("SELECT id FROM chats WHERE chat_id = ?", Long.class, chatId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    private boolean subscriptionExists(long chatId, String url) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                    SELECT 1
                    FROM chats_links cl
                    JOIN chats c ON c.id = cl.chat_id
                    JOIN links l ON l.id = cl.link_id
                    WHERE c.chat_id = ? AND l.url = ?
                )
                """, Boolean.class, chatId, url);
        return Boolean.TRUE.equals(exists);
    }

    private LinkRecord findLinkByUrl(String url) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT id, url FROM links WHERE url = ?",
                    (rs, rowNum) -> new LinkRecord(rs.getLong("id"), rs.getString("url")),
                    url);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    private SubscriptionRow findSubscription(long chatId, String url) {
        try {
            return jdbcTemplate.queryForObject(
                    """
                    SELECT cl.id AS chat_link_id, l.id AS link_id, l.url
                    FROM chats_links cl
                    JOIN chats c ON c.id = cl.chat_id
                    JOIN links l ON l.id = cl.link_id
                    WHERE c.chat_id = ? AND l.url = ?
                    """,
                    (rs, rowNum) ->
                            new SubscriptionRow(rs.getLong("chat_link_id"), rs.getLong("link_id"), rs.getString("url")),
                    chatId,
                    url);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    private Map<Long, List<String>> loadTagsByChatId(long chatId) {
        Map<Long, List<String>> tagsByChatLinkId = new LinkedHashMap<>();

        jdbcTemplate.query(
                """
                SELECT cl.id AS chat_link_id, clt.tag
                FROM chats_links cl
                JOIN chats c ON c.id = cl.chat_id
                LEFT JOIN chat_link_tags clt ON clt.chat_link_id = cl.id
                WHERE c.chat_id = ?
                ORDER BY cl.id, clt.tag
                """,
                rs -> {
                    long chatLinkId = rs.getLong("chat_link_id");
                    tagsByChatLinkId.computeIfAbsent(chatLinkId, ignored -> new ArrayList<>());

                    String tag = rs.getString("tag");
                    if (tag != null) {
                        tagsByChatLinkId.get(chatLinkId).add(tag);
                    }
                },
                chatId);

        return tagsByChatLinkId;
    }

    private List<String> loadTagsByChatLinkId(long chatLinkId) {
        return jdbcTemplate.query(
                "SELECT tag FROM chat_link_tags WHERE chat_link_id = ? ORDER BY tag",
                (rs, rowNum) -> rs.getString("tag"),
                chatLinkId);
    }

    private void deleteOrphanLinks() {
        jdbcTemplate.update("""
                DELETE FROM links l
                WHERE NOT EXISTS (
                    SELECT 1 FROM chats_links cl WHERE cl.link_id = l.id
                )
                """);
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return new ArrayList<>(new LinkedHashSet<>(tags));
    }

    private record LinkRecord(long id, String url) {}

    private record SubscriptionRow(long chatLinkId, long linkId, String url) {}
}
