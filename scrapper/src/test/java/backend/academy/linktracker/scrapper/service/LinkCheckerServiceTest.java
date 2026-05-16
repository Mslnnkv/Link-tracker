package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.github.GitHubClient;
import backend.academy.linktracker.scrapper.client.stackoverflow.StackOverflowClient;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import backend.academy.linktracker.scrapper.service.update.LinkCheckResult;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LinkCheckerServiceTest {

    private GitHubClient gitHubClient;
    private StackOverflowClient stackOverflowClient;
    private LinkCheckerService linkCheckerService;

    @BeforeEach
    void setUp() {
        gitHubClient = mock(GitHubClient.class);
        stackOverflowClient = mock(StackOverflowClient.class);
        linkCheckerService = new LinkCheckerService(gitHubClient, stackOverflowClient, new LinkParser());
    }

    @Test
    void githubLinkReturnsLastUpdate() {
        Instant expected = Instant.parse("2024-01-01T10:00:00Z");
        when(gitHubClient.getLastUpdate("user", "repo")).thenReturn(expected);

        Instant actual = linkCheckerService.getLastUpdated("https://github.com/user/repo");

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void stackOverflowLinkReturnsLastUpdate() {
        Instant expected = Instant.parse("2024-01-01T10:00:00Z");
        when(stackOverflowClient.getLastUpdate(123456L)).thenReturn(expected);

        Instant actual = linkCheckerService.getLastUpdated("https://stackoverflow.com/questions/123456/test");

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void githubCheckUpdatesReturnsChangesAndMaxCreationTime() {
        Instant since = Instant.parse("2024-01-01T10:00:00Z");
        LinkChange first =
                new LinkChange("GitHub Issue", "Issue", "alice", Instant.parse("2024-01-02T10:00:00Z"), "one");
        LinkChange second = new LinkChange("GitHub PR", "PR", "bob", Instant.parse("2024-01-03T10:00:00Z"), "two");

        when(gitHubClient.getNewIssuesAndPullRequests("user", "repo", since)).thenReturn(List.of(first, second));

        LinkCheckResult result = linkCheckerService.checkUpdates("https://github.com/user/repo", since);

        assertThat(result.actualLastUpdated()).isEqualTo(second.createdAt());
        assertThat(result.changes()).containsExactly(first, second);
    }

    @Test
    void stackOverflowCheckUpdatesReturnsChangesAndMaxCreationTime() {
        Instant since = Instant.parse("2024-01-01T10:00:00Z");
        LinkChange change = new LinkChange(
                "StackOverflow answer", "Question title", "alice", Instant.parse("2024-01-02T10:00:00Z"), "answer");

        when(stackOverflowClient.getNewAnswersAndComments(123456L, since)).thenReturn(List.of(change));

        LinkCheckResult result =
                linkCheckerService.checkUpdates("https://stackoverflow.com/questions/123456/test", since);

        assertThat(result.actualLastUpdated()).isEqualTo(change.createdAt());
        assertThat(result.changes()).containsExactly(change);
    }

    @Test
    void noChangesKeepsSinceAsActualLastUpdated() {
        Instant since = Instant.parse("2024-01-01T10:00:00Z");
        when(gitHubClient.getNewIssuesAndPullRequests("user", "repo", since)).thenReturn(List.of());

        LinkCheckResult result = linkCheckerService.checkUpdates("https://github.com/user/repo", since);

        assertThat(result.actualLastUpdated()).isEqualTo(since);
        assertThat(result.changes()).isEmpty();
    }

    @Test
    void invalidLinkThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> linkCheckerService.getLastUpdated("https://aaaa.ru"));
        assertThrows(
                IllegalArgumentException.class,
                () -> linkCheckerService.checkUpdates("https://aaaa.ru", Instant.now()));
    }
}
