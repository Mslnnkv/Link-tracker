package backend.academy.linktracker.scrapper.service;

import java.net.URI;
import java.net.URISyntaxException;
import org.springframework.stereotype.Component;

@Component
public class LinkParser {

    public GitHubLinkData parseGitHub(String url) {
        try {
            URI uri = new URI(url);

            if (!isGitHubHost(uri)) {
                throw new IllegalArgumentException("Unsupported GitHub link: " + url);
            }

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                throw new IllegalArgumentException("Unsupported GitHub link: " + url);
            }

            String[] parts = path.split("/");

            if (parts.length != 3 || parts[1].isBlank() || parts[2].isBlank()) {
                throw new IllegalArgumentException("Unsupported GitHub link: " + url);
            }

            String owner = parts[1];
            String repo = parts[2];

            return new GitHubLinkData(owner, repo);

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        }
    }

    public boolean isGitHubLink(String url) {
        try {
            URI uri = new URI(url);

            if (!isGitHubHost(uri)) {
                return false;
            }

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                return false;
            }

            String[] parts = path.split("/");
            return parts.length == 3
                && !parts[1].isBlank()
                && !parts[2].isBlank();

        } catch (URISyntaxException e) {
            return false;
        }
    }

    public StackOverflowLinkData parseStackOverflow(String url) {
        try {
            URI uri = new URI(url);

            if (!isStackOverflowHost(uri)) {
                throw new IllegalArgumentException("Unsupported StackOverflow link: " + url);
            }

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                throw new IllegalArgumentException("Unsupported StackOverflow link: " + url);
            }

            String[] parts = path.split("/");

            if (parts.length < 3 || !"questions".equals(parts[1]) || parts[2].isBlank()) {
                throw new IllegalArgumentException("Unsupported StackOverflow link: " + url);
            }

            long questionId = Long.parseLong(parts[2]);
            return new StackOverflowLinkData(questionId);

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid StackOverflow question id in URL: " + url, e);
        }
    }

    public boolean isStackOverflowLink(String url) {
        try {
            URI uri = new URI(url);

            if (!isStackOverflowHost(uri)) {
                return false;
            }

            String path = uri.getPath();
            if (path == null || path.isBlank()) {
                return false;
            }

            String[] parts = path.split("/");

            if (parts.length < 3 || !"questions".equals(parts[1]) || parts[2].isBlank()) {
                return false;
            }

            Long.parseLong(parts[2]);
            return true;

        } catch (URISyntaxException | NumberFormatException e) {
            return false;
        }
    }

    private boolean isGitHubHost(URI uri) {
        String host = uri.getHost();
        return "github.com".equals(host) || "www.github.com".equals(host);
    }

    private boolean isStackOverflowHost(URI uri) {
        String host = uri.getHost();
        return "stackoverflow.com".equals(host) || "www.stackoverflow.com".equals(host);
    }

    public record GitHubLinkData(String owner, String repo) {
    }

    public record StackOverflowLinkData(long questionId) {
    }
}
