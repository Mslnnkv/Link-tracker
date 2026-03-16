package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TrackedLinkRepositoryTest {

    private TrackedLinkRepository trackedLinkRepository;

    @BeforeEach
    void setUp() {
        trackedLinkRepository = new TrackedLinkRepository();
    }

    @Test
    void findLinkByChatIdTest() {
        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(1L);
        trackedLink.setUrl("https://github.com/user/repo");
        trackedLink.getTgChatIds().add(1L);

        trackedLinkRepository.save(trackedLink);

        TrackedLink result = trackedLinkRepository.findByUrlAndChatId("https://github.com/user/repo", 1L);

        assertNotNull(result);
    }

    @Test
    void remoteChatIdLinkTest() {
        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(1L);
        trackedLink.setUrl("https://github.com/user/repo");
        trackedLink.getTgChatIds().add(1L);

        trackedLinkRepository.save(trackedLink);
        trackedLinkRepository.deleteByUrlAndChatId("https://github.com/user/repo", 1L);

        assertFalse(trackedLinkRepository.existsByUrlAndChatId("https://github.com/user/repo", 1L));
    }
}
