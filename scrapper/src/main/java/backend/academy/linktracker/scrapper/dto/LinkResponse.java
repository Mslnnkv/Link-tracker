package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class LinkResponse {
    long id;
    String url;
    List<String> tags;
    List<String> filters = new ArrayList<>();
}
