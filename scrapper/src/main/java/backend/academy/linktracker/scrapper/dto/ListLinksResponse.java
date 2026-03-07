package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class ListLinksResponse {
    private final List<LinkResponse> links;
    private final int size;
}
