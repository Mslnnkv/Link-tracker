package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LinkParserTest {

    private LinkParser linkParser;

    @BeforeEach
    void setUp() {
        linkParser = new LinkParser();
    }

    @Test
    void githubLink_parseCorrectly() {
        LinkParser.GitHubLinkData data = linkParser.parseGitHub("https://github.com/user/repo");

        assertEquals("user", data.owner());
        assertEquals("repo", data.repo());
    }

    @Test
    void invalidLink_exception() {
        assertThrows(IllegalArgumentException.class, () -> linkParser.parseGitHub("https://github.com/user"));
    }

    @Test
    void githubLink() {
        assertTrue(linkParser.isGitHubLink("https://github.com/user/repo"));
    }

    @Test
    void invalidLinkGitlab() {
        assertFalse(linkParser.isGitHubLink("https://gitlab.com/user/repo"));
    }

    @Test
    void invalidStackOverflowLink_exception() {
        assertThrows(
                IllegalArgumentException.class,
                () -> linkParser.parseStackOverflow("https://stackoverflow.com/questions/abc/test"));
    }

    @Test
    void correctStackOverflow() {
        assertTrue(linkParser.isStackOverflowLink("https://stackoverflow.com/questions/123456/test-title"));
    }

    @Test
    void invalidStackOverflowLink() {
        assertFalse(linkParser.isStackOverflowLink("https://stackoverflow.com/tags/java"));
    }
}
