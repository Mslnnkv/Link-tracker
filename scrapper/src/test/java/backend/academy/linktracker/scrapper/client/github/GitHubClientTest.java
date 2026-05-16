package backend.academy.linktracker.scrapper.client.github;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.service.update.LinkChange;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

class GitHubClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void shouldBuildMessagesForNewIssueAndPullRequest() {
        Instant since = Instant.parse("2024-01-01T00:00:00Z");
        String longBody = "a".repeat(250);

        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .withQueryParam("since", equalTo(since.toString()))
                .willReturn(okJson("""
                        [
                          {
                            "title": "New issue",
                            "body": "%s",
                            "created_at": "2024-01-02T10:00:00Z",
                            "user": { "login": "alice" }
                          },
                          {
                            "title": "New PR",
                            "body": "pull request description",
                            "created_at": "2024-01-03T10:00:00Z",
                            "user": { "login": "bob" },
                            "pull_request": { "url": "https://api.github.com/repos/user/repo/pulls/1" }
                          },
                          {
                            "title": "Old issue",
                            "body": "old",
                            "created_at": "2023-12-31T10:00:00Z",
                            "user": { "login": "old-user" }
                          }
                        ]
                        """.formatted(longBody))));

        GitHubClient client = new GitHubClient(
                RestClient.builder().baseUrl(wireMock.baseUrl()).build());

        List<LinkChange> changes = client.getNewIssuesAndPullRequests("user", "repo", since);

        assertThat(changes).hasSize(2);

        assertThat(changes.get(0).source()).isEqualTo("GitHub Issue");
        assertThat(changes.get(0).title()).isEqualTo("New issue");
        assertThat(changes.get(0).username()).isEqualTo("alice");
        assertThat(changes.get(0).createdAt()).isEqualTo(Instant.parse("2024-01-02T10:00:00Z"));
        assertThat(changes.get(0).preview()).hasSize(200);

        assertThat(changes.get(1).source()).isEqualTo("GitHub PR");
        assertThat(changes.get(1).title()).isEqualTo("New PR");
        assertThat(changes.get(1).username()).isEqualTo("bob");
        assertThat(changes.get(1).preview()).isEqualTo("pull request description");
    }
}
