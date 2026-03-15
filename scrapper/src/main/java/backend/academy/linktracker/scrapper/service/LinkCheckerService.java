package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.github.GitHubClient;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkCheckerService {

    private final GitHubClient gitHubClient;
    private final LinkParser linkParser;

    public Instant getLastUpdated(String url) {
        if (!linkParser.isGitHubLink(url)) {
            throw new IllegalArgumentException("Поддерживаются только ссылки github" + url);
        }

        LinkParser.GitHubLinkData gitHubLinkData = linkParser.parseGitHub(url);
        return gitHubClient.getLastUpdate(gitHubLinkData.owner(), gitHubLinkData.repo());
    }
}
