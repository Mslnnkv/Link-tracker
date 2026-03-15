package backend.academy.linktracker.scrapper.repository.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class TrackedLink {
    private long id;
    private String url;
    private Instant lastUpdated;
    private List<Long> tgChatIds = new ArrayList<>();
}
