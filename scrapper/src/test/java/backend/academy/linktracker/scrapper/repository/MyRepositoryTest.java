package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MyRepositoryTest {

    private MyRepository myRepository;

    @BeforeEach
    void setUp() {
        myRepository = new MyRepository();
    }

    @Test
    void newChat_addToRepository() {
        myRepository.addChat(1L);

        assertTrue(myRepository.chatExists(1L));
    }

    @Test
    void deleteChat() {
        myRepository.addChat(1L);
        myRepository.removeChat(1L);

        assertFalse(myRepository.chatExists(1L));
    }

    @Test
    void addLinkTest() {
        myRepository.addChat(1L);

        LinkResponse link = new LinkResponse();
        link.setId(1L);
        link.setUrl("https://github.com/user/repo");

        myRepository.addLinkByChatId(1L, link);

        assertTrue(myRepository.containsLink(1L, "https://github.com/user/repo"));
    }

    @Test
    void deleteLink_notExistInRepo() {
        myRepository.addChat(1L);

        LinkResponse link = new LinkResponse();
        link.setId(1L);
        link.setUrl("https://github.com/user/repo");

        myRepository.addLinkByChatId(1L, link);
        myRepository.removeLinkByChatId(1L, "https://github.com/user/repo");

        assertFalse(myRepository.containsLink(1L, "https://github.com/user/repo"));
    }
}
