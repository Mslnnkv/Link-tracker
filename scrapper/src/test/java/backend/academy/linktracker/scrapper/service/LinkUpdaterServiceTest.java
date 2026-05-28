package backend.academy.linktracker.scrapper.service;

import static backend.academy.linktracker.scrapper.config.ApplicationConfig.DatabaseAccessType.SQL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.config.ApplicationConfig;
import backend.academy.linktracker.scrapper.dto.event.LinkUpdate;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import backend.academy.linktracker.scrapper.service.notification.UpdateNotificationSender;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import backend.academy.linktracker.scrapper.service.update.LinkCheckResult;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class LinkUpdaterServiceTest {

    private TrackedLinkRepository trackedLinkRepository;
    private LinkCheckerService linkCheckerService;
    private UpdateNotificationSender notificationSender;
    private ExecutorService executor;
    private LinkUpdaterService linkUpdaterService;

    @BeforeEach
    void setUp() {
        trackedLinkRepository = mock(TrackedLinkRepository.class);
        linkCheckerService = mock(LinkCheckerService.class);
        notificationSender = mock(UpdateNotificationSender.class);
        executor = Executors.newFixedThreadPool(2);

        linkUpdaterService = new LinkUpdaterService(
                trackedLinkRepository, linkCheckerService, notificationSender, applicationConfig(), executor);
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void linkWithUpdateSendsDetailedNotification() {
        TrackedLink trackedLink = trackedLink(
                1L, "https://github.com/user/repo", Instant.parse("2024-01-01T10:00:00Z"), List.of(10L, 20L));

        LinkChange change = new LinkChange(
                "GitHub Issue", "Issue title", "alice", Instant.parse("2024-01-02T10:00:00Z"), "issue preview");

        when(trackedLinkRepository.findBatchForUpdate(any(Instant.class), eq(2)))
                .thenReturn(List.of(trackedLink), List.of());
        when(linkCheckerService.checkUpdates(trackedLink.getUrl(), trackedLink.getLastUpdated()))
                .thenReturn(new LinkCheckResult(change.createdAt(), List.of(change)));

        linkUpdaterService.checkUpdates();

        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(notificationSender).sendUpdate(captor.capture());

        LinkUpdate update = captor.getValue();
        assertThat(update.id()).isEqualTo(1L);
        assertThat(update.url()).isEqualTo(trackedLink.getUrl());
        assertThat(update.tgChatIds()).containsExactly(10L, 20L);
        assertThat(update.description())
                .contains("GitHub Issue")
                .contains("Issue title")
                .contains("alice")
                .contains("issue preview");

        verify(trackedLinkRepository).updateTimestamps(eq(1L), any(Instant.class), eq(change.createdAt()));
    }

    @Test
    void newLinkOnlyInitializesLastUpdatedWithoutNotification() {
        TrackedLink trackedLink = trackedLink(1L, "https://github.com/user/repo", null, List.of(10L));
        Instant actualLastUpdated = Instant.parse("2024-01-02T10:00:00Z");

        when(trackedLinkRepository.findBatchForUpdate(any(Instant.class), eq(2)))
                .thenReturn(List.of(trackedLink), List.of());
        when(linkCheckerService.getLastUpdated(trackedLink.getUrl())).thenReturn(actualLastUpdated);

        linkUpdaterService.checkUpdates();

        verify(trackedLinkRepository).updateTimestamps(eq(1L), any(Instant.class), eq(actualLastUpdated));
        verifyNoInteractions(notificationSender);
    }

    @Test
    void failedLinkDoesNotStopOtherLinks() {
        TrackedLink failed =
                trackedLink(1L, "https://github.com/bad/repo", Instant.parse("2024-01-01T10:00:00Z"), List.of(10L));
        TrackedLink successful =
                trackedLink(2L, "https://github.com/good/repo", Instant.parse("2024-01-01T10:00:00Z"), List.of(20L));

        LinkChange change =
                new LinkChange("GitHub PR", "PR title", "bob", Instant.parse("2024-01-02T10:00:00Z"), "pr preview");

        when(trackedLinkRepository.findBatchForUpdate(any(Instant.class), eq(2)))
                .thenReturn(List.of(failed, successful), List.of());
        when(linkCheckerService.checkUpdates(eq(failed.getUrl()), any(Instant.class)))
                .thenThrow(new RuntimeException("api down"));
        when(linkCheckerService.checkUpdates(eq(successful.getUrl()), any(Instant.class)))
                .thenReturn(new LinkCheckResult(change.createdAt(), List.of(change)));

        linkUpdaterService.checkUpdates();

        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(notificationSender, times(2)).sendUpdate(captor.capture());

        List<String> descriptions =
                captor.getAllValues().stream().map(LinkUpdate::description).toList();

        assertThat(descriptions).anyMatch(description -> description.contains("api down"));
        assertThat(descriptions).anyMatch(description -> description.contains("PR title"));
    }

    private TrackedLink trackedLink(long id, String url, Instant lastUpdated, List<Long> chatIds) {
        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(id);
        trackedLink.setUrl(url);
        trackedLink.setLastUpdated(lastUpdated);
        trackedLink.setTgChatIds(chatIds);
        return trackedLink;
    }

    private ApplicationConfig applicationConfig() {
        return new ApplicationConfig(
                SQL,
                new ApplicationConfig.Stackoverflow("test-key", "test-token"),
                new ApplicationConfig.Github("test-token"),
                new ApplicationConfig.Bot("http://localhost:8080"),
                new ApplicationConfig.Scheduler(60_000L, Duration.ZERO, 2, 2),
                new ApplicationConfig.Notification(ApplicationConfig.NotificationTransport.KAFKA),
                new ApplicationConfig.Kafka("link-updates"));
    }
}
