package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class InMemoryLinkRepositoryTest {

    private InMemoryLinkRepository inMemoryLinkRepository;

    @BeforeEach
    void setUp() {
        inMemoryLinkRepository = new InMemoryLinkRepository();
    }

    @Test
    void newChat_addToRepository() {
        inMemoryLinkRepository.addChat(1L);

        assertTrue(inMemoryLinkRepository.chatExists(1L));
    }

    @Test
    void deleteChat() {
        inMemoryLinkRepository.addChat(1L);
        inMemoryLinkRepository.removeChat(1L);

        assertFalse(inMemoryLinkRepository.chatExists(1L));
    }

    @Test
    void addLinkTest() {
        inMemoryLinkRepository.addChat(1L);

        LinkResponse link = new LinkResponse(1L, "https://github.com/user/repo", List.of());

        inMemoryLinkRepository.addLinkByChatId(1L, link);

        assertTrue(inMemoryLinkRepository.containsLink(1L, "https://github.com/user/repo"));
    }

    @Test
    void deleteLink_notExistInRepo() {
        inMemoryLinkRepository.addChat(1L);

        LinkResponse link = new LinkResponse(1L, "https://github.com/user/repo", List.of());

        inMemoryLinkRepository.addLinkByChatId(1L, link);
        inMemoryLinkRepository.removeLinkByChatId(1L, "https://github.com/user/repo");

        assertFalse(inMemoryLinkRepository.containsLink(1L, "https://github.com/user/repo"));
    }
}
