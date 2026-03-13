package backend.academy.linktracker.scrapper.dto;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ListLinksResponse {

    private final List<LinkResponse> links;
    private final int size;
}
