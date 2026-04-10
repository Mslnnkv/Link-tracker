package backend.academy.linktracker.scrapper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LinkResolver {

    private static final short GITHUB_LINK_TYPE = 1;
    private static final short STACKOVERFLOW_LINK_TYPE = 2;
    private static final short ACTIVE_STATUS = 1;

    private final LinkParser linkParser;

    public short resolveLinkType(String url) {
        if (linkParser.isGitHubLink(url)) {
            return GITHUB_LINK_TYPE;
        }

        if (linkParser.isStackOverflowLink(url)) {
            return STACKOVERFLOW_LINK_TYPE;
        }

        throw new IllegalArgumentException("Supported links are GitHub and StackOverflow: " + url);
    }

    public short activeStatus() {
        return ACTIVE_STATUS;
    }
}
