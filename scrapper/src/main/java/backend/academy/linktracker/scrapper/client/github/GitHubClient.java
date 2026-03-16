package backend.academy.linktracker.scrapper.client.github;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GitHubClient {

    private final RestClient githubRestClient;

    public Instant getLastUpdate(String owner, String repo) {
        GitHubRepositoryResponse response = githubRestClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .body(GitHubRepositoryResponse.class);

        if (response == null) {
            throw new IllegalStateException();
        }

        if (response.updatedAt() == null) {
            throw new IllegalStateException();
        }

        return Instant.parse(response.updatedAt());
    }
}
