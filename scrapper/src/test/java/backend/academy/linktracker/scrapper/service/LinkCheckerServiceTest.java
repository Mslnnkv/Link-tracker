package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.github.GitHubClient;
import backend.academy.linktracker.scrapper.client.stackoverflow.StackOverflowClient;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LinkCheckerServiceTest {

    private GitHubClient gitHubClient;
    private StackOverflowClient stackOverflowClient;
    private LinkCheckerService linkCheckerService;

    @BeforeEach
    void setUp() {
        gitHubClient = mock(GitHubClient.class);
        stackOverflowClient = mock(StackOverflowClient.class);
        LinkParser linkParser = new LinkParser();
        linkCheckerService = new LinkCheckerService(gitHubClient, stackOverflowClient, linkParser);
    }

    @Test
    void githubLink() {
        Instant expected = Instant.parse("2024-01-01T10:00:00Z");
        when(gitHubClient.getLastUpdate("user", "repo")).thenReturn(expected);

        Instant actual = linkCheckerService.getLastUpdated("https://github.com/user/repo");

        assertEquals(expected, actual);
    }

    @Test
    void stackOverflowLink() {
        Instant expected = Instant.parse("2024-01-01T10:00:00Z");
        when(stackOverflowClient.getLastUpdate(123456L)).thenReturn(expected);

        Instant actual = linkCheckerService.getLastUpdated("https://stackoverflow.com/questions/123456/test");

        assertEquals(expected, actual);
    }

    @Test
    void invalidLinkTest() {
        assertThrows(IllegalArgumentException.class, () -> linkCheckerService.getLastUpdated("https://aaaa.ru"));
    }
}
