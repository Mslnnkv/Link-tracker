package backend.academy.linktracker.bot.dto.request;

import java.util.ArrayList;
import java.util.List;

public record AddLinkRequest(String link, List<String> tags, List<String> filters) {

    public AddLinkRequest(String link, List<String> tags) {
        this(link, tags, new ArrayList<>());
    }
}
