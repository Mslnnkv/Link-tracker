package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.github.GitHubClient;
import backend.academy.linktracker.scrapper.client.stackoverflow.StackOverflowClient;
import backend.academy.linktracker.scrapper.service.update.LinkChange;
import backend.academy.linktracker.scrapper.service.update.LinkCheckResult;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkCheckerService {

    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final LinkParser linkParser;

    public Instant getLastUpdated(String url) {
        if (linkParser.isGitHubLink(url)) {
            LinkParser.GitHubLinkData gitHubLinkData = linkParser.parseGitHub(url);
            return gitHubClient.getLastUpdate(gitHubLinkData.owner(), gitHubLinkData.repo());
        }

        if (linkParser.isStackOverflowLink(url)) {
            LinkParser.StackOverflowLinkData stackOverflowLinkData = linkParser.parseStackOverflow(url);
            return stackOverflowClient.getLastUpdate(stackOverflowLinkData.questionId());
        }

        throw new IllegalArgumentException("Поддерживаются только ссылки GitHub и StackOverflow: " + url);
    }

    public LinkCheckResult checkUpdates(String url, Instant since) {
        if (linkParser.isGitHubLink(url)) {
            LinkParser.GitHubLinkData data = linkParser.parseGitHub(url);
            List<LinkChange> changes = gitHubClient.getNewIssuesAndPullRequests(data.owner(), data.repo(), since);
            Instant actualLastUpdated = changes.stream()
                    .map(LinkChange::createdAt)
                    .max(Instant::compareTo)
                    .orElse(since);
            return new LinkCheckResult(actualLastUpdated, changes);
        }

        if (linkParser.isStackOverflowLink(url)) {
            LinkParser.StackOverflowLinkData data = linkParser.parseStackOverflow(url);
            List<LinkChange> changes = stackOverflowClient.getNewAnswersAndComments(data.questionId(), since);
            Instant actualLastUpdated = changes.stream()
                    .map(LinkChange::createdAt)
                    .max(Instant::compareTo)
                    .orElse(since);
            return new LinkCheckResult(actualLastUpdated, changes);
        }

        throw new IllegalArgumentException("Supported only GitHub and StackOverflow links: " + url);
    }
}
