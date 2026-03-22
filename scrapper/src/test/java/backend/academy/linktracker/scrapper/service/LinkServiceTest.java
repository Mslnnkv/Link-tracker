package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.InMemoryLinkRepository;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LinkServiceTest {

    private InMemoryLinkRepository inMemoryLinkRepository;
    private LinkService linkService;

    @BeforeEach
    void setUp() {
        inMemoryLinkRepository = new InMemoryLinkRepository();
        TrackedLinkRepository trackedLinkRepository = new TrackedLinkRepository();
        linkService = new LinkService(inMemoryLinkRepository, trackedLinkRepository);
    }

    @Test
    void newChatTest() {
        linkService.addChat(1L);

        assertTrue(inMemoryLinkRepository.chatExists(1L));
    }

    @Test
    void chatAlreadyExists_ecxeption() {
        linkService.addChat(1L);

        assertThrows(ChatAlreadyExistException.class, () -> linkService.addChat(1L));
    }

    @Test
    void deleteChatTest() {
        linkService.addChat(1L);

        linkService.removeChat(1L);

        assertFalse(inMemoryLinkRepository.chatExists(1L));
    }

    @Test
    void emptyChat() {
        linkService.addChat(1L);

        ListLinksResponse response = linkService.getLinks(1L);

        assertEquals(0, response.size());
        assertTrue(response.links().isEmpty());
    }

    @Test
    void addLinkToCorrectChat() {
        linkService.addChat(1L);

        AddLinkRequest request = new AddLinkRequest();
        request.setLink("https://github.com/user/repo");
        request.setTags(List.of("work", "java"));
        request.setFilters(List.of("filter1"));

        LinkResponse response = linkService.addLink(1L, request);

        assertEquals("https://github.com/user/repo", response.getUrl());
        assertEquals(List.of("work", "java"), response.getTags());
        assertEquals(List.of("filter1"), response.getFilters());
    }

    @Test
    void addLinkToInvalidChat() {
        AddLinkRequest request = new AddLinkRequest();
        request.setLink("https://github.com/user/repo");

        assertThrows(ChatNotExistException.class, () -> linkService.addLink(1L, request));
    }

    @Test
    void addAlreadyTrackedLink() {
        linkService.addChat(1L);

        AddLinkRequest request = new AddLinkRequest();
        request.setLink("https://github.com/user/repo");

        linkService.addLink(1L, request);

        assertThrows(LinkAlreadyTrackedException.class, () -> linkService.addLink(1L, request));
    }

    @Test
    void deleteExistingLink() {
        linkService.addChat(1L);

        AddLinkRequest request = new AddLinkRequest();
        request.setLink("https://github.com/user/repo");

        linkService.addLink(1L, request);

        LinkResponse removed = linkService.removeLink(1L, "https://github.com/user/repo");

        assertEquals("https://github.com/user/repo", removed.getUrl());
    }

    @Test
    void deleteNonExistingLink() {
        linkService.addChat(1L);

        assertThrows(LinkNotFoundException.class, () -> linkService.removeLink(1L, "https://github.com/user/repo"));
    }
}
