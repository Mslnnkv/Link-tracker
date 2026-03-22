package backend.academy.linktracker.scrapper.dto.request;

import java.util.List;

public record AddLinkRequest(String link, List<String> tags, List<String> filters) {

    public AddLinkRequest(String link, List<String> tags) {
        this(link, tags, List.of());
    }
}
