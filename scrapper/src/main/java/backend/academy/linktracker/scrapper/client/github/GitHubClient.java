package backend.academy.linktracker.scrapper.client.github;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
}
