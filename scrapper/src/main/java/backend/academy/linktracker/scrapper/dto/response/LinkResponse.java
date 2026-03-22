package backend.academy.linktracker.scrapper.dto.response;

import java.util.ArrayList;
import java.util.List;

public record LinkResponse(long id, String url, List<String> tags, List<String> filters) {

    public LinkResponse(long id, String url, List<String> tags) {
        this(id, url, tags, new ArrayList<>());
    }
}
