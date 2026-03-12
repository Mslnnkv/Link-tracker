package backend.academy.linktracker.scrapper.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LinkResponse {
    long id;
    String url;
    List<String> tags;
    List<String> filters = new ArrayList<>();
}
