package backend.academy.linktracker.scrapper.client.github;

import backend.academy.linktracker.scrapper.service.update.LinkChange;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubClient {

    private final RestClient githubRestClient;

    public Instant getLastUpdate(String owner, String repo) {
        GitHubRepositoryResponse response;
        try {
            response = githubRestClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(GitHubRepositoryResponse.class);
        } catch (RestClientResponseException e) {
            log.atError().addKeyValue("exception", e.getResponseBodyAsString()).log();
            throw e;
        }

        if (response == null) {
            log.atError().addKeyValue("exception", "GitHub response is empty").log();
            throw new IllegalStateException();
        }

        if (response.updatedAt() == null) {
            log.atError().addKeyValue("exception", "GitHub updatedAt is empty").log();
            throw new IllegalStateException();
        }

        return Instant.parse(response.updatedAt());
    }

    public List<LinkChange> getNewIssuesAndPullRequests(String owner, String repo, Instant since) {
        List<GitHubIssueResponse> response = githubRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/issues")
                        .queryParam("state", "all")
                        .queryParam("sort", "created")
                        .queryParam("direction", "asc")
                        .queryParam("since", since.toString())
                        .queryParam("per_page", 100)
                        .build(owner, repo))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null) {
            return List.of();
        }

        return response.stream()
                .filter(issue -> issue.createdAt() != null)
                .filter(issue -> Instant.parse(issue.createdAt()).isAfter(since))
                .map(issue -> new LinkChange(
                        issue.pullRequest() == null ? "GitHub Issue" : "GitHub PR",
                        issue.title(),
                        issue.user() == null ? "unknown" : issue.user().login(),
                        Instant.parse(issue.createdAt()),
                        preview(issue.body())))
                .toList();
    }

    private String preview(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 200 ? normalized : normalized.substring(0, 200);
    }

    public record GitHubIssueResponse(
            String title,
            String body,
            User user,
            @JsonProperty("created_at") String createdAt,
            @JsonProperty("pull_request") Object pullRequest) {
        public record User(String login) {}
    }
}
