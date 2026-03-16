package backend.academy.linktracker.scrapper.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.bot.BotClient;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LinkUpdaterServiceTest {

    private TrackedLinkRepository trackedLinkRepository;
    private LinkCheckerService linkCheckerService;
    private BotClient botClient;
    private LinkUpdaterService linkUpdaterService;

    @BeforeEach
    void setUp() {
        trackedLinkRepository = mock(TrackedLinkRepository.class);
        linkCheckerService = mock(LinkCheckerService.class);
        botClient = mock(BotClient.class);

        linkUpdaterService = new LinkUpdaterService(trackedLinkRepository, linkCheckerService, botClient);
    }

    @Test
    void linkWithUpdate_notification() {
        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(1L);
        trackedLink.setUrl("https://github.com/user/repo");
        trackedLink.setLastUpdated(Instant.parse("2024-01-01T10:00:00Z"));
        trackedLink.setTgChatIds(List.of(1L, 2L));

        when(trackedLinkRepository.findAll()).thenReturn(List.of(trackedLink));
        when(linkCheckerService.getLastUpdated("https://github.com/user/repo"))
                .thenReturn(Instant.parse("2024-01-02T10:00:00Z"));

        linkUpdaterService.checkUpdates();

        verify(botClient).sendUpdate(any());
    }
}
