package backend.academy.linktracker.scrapper.integrationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.ScrapperApplication;
import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ScrapperApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
abstract class AbstractLinkServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private LinkService linkService;

    @Autowired
    private TrackedLinkRepository trackedLinkRepository;

    protected abstract Class<?> expectedLinkServiceClass();

    protected abstract Class<?> expectedTrackedLinkRepositoryClass();

    @Test
    void usesExpectedImplementationForConfiguredAccessType() {
        assertEquals(expectedLinkServiceClass(), AopProxyUtils.ultimateTargetClass(linkService));
        assertEquals(expectedTrackedLinkRepositoryClass(), AopProxyUtils.ultimateTargetClass(trackedLinkRepository));
    }

    @Test
    void addLinkStoresDataInDatabase() {
        linkService.addChat(1L);

        linkService.addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of("java")));

        assertEquals(1L, countRows("chats"));
        assertEquals(1L, countRows("links"));
        assertEquals(1L, countRows("chats_links"));
        assertEquals(1L, countRows("chat_link_tags"));

        Boolean linkExists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM links WHERE url = ?)", Boolean.class, "https://github.com/user/repo");
        assertTrue(Boolean.TRUE.equals(linkExists));
    }

    @Test
    void removeLinkDeletesDataFromDatabase() {
        linkService.addChat(1L);
        linkService.addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of("java")));

        linkService.removeLink(1L, "https://github.com/user/repo");

        assertEquals(1L, countRows("chats"));
        assertEquals(0L, countRows("links"));
        assertEquals(0L, countRows("chats_links"));
        assertEquals(0L, countRows("chat_link_tags"));
    }

    @Test
    void addDuplicateLinkThrowsException() {
        linkService.addChat(1L);
        linkService.addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of("java")));

        assertThrows(
                LinkAlreadyTrackedException.class,
                () -> linkService.addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of("java"))));
    }

    @Test
    void updateLinkPersistsNewTimestampsInDatabase() {
        linkService.addChat(1L);
        long linkId = linkService
                .addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of()))
                .id();

        Instant checkedAt = Instant.parse("2026-01-01T10:15:30Z");
        Instant lastUpdatedAt = Instant.parse("2026-01-02T11:20:35Z");

        trackedLinkRepository.updateTimestamps(linkId, checkedAt, lastUpdatedAt);

        Timestamp persistedCheckedAt =
                jdbcTemplate.queryForObject("SELECT checked_at FROM links WHERE id = ?", Timestamp.class, linkId);
        Timestamp persistedLastUpdatedAt =
                jdbcTemplate.queryForObject("SELECT last_updated_at FROM links WHERE id = ?", Timestamp.class, linkId);

        assertEquals(checkedAt, persistedCheckedAt.toInstant());
        assertEquals(lastUpdatedAt, persistedLastUpdatedAt.toInstant());
    }

    @Test
    void findBatchForUpdateReturnsLimitedOldLinksWithChatIds() {
        linkService.addChat(1L);
        linkService.addChat(2L);
        linkService.addChat(3L);

        long firstLinkId = linkService
                .addLink(1L, new AddLinkRequest("https://github.com/user/repo", List.of()))
                .id();
        linkService.addLink(2L, new AddLinkRequest("https://github.com/user/repo", List.of()));

        long secondLinkId = linkService
                .addLink(3L, new AddLinkRequest("https://stackoverflow.com/questions/123/test", List.of()))
                .id();

        Instant oldCheckedAt = Instant.parse("2024-01-01T10:00:00Z");
        Instant freshCheckedAt = Instant.parse("2024-01-03T10:00:00Z");

        trackedLinkRepository.updateTimestamps(firstLinkId, oldCheckedAt, Instant.parse("2024-01-01T11:00:00Z"));
        trackedLinkRepository.updateTimestamps(secondLinkId, freshCheckedAt, Instant.parse("2024-01-03T11:00:00Z"));

        List<TrackedLink> batch = trackedLinkRepository.findBatchForUpdate(Instant.parse("2024-01-02T00:00:00Z"), 1);

        assertEquals(1, batch.size());
        assertEquals(firstLinkId, batch.getFirst().getId());
        assertEquals("https://github.com/user/repo", batch.getFirst().getUrl());
        assertEquals(2, batch.getFirst().getTgChatIds().size());
        assertTrue(batch.getFirst().getTgChatIds().containsAll(List.of(1L, 2L)));
    }
}
