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

    private long id;
    private String url;
    private List<String> tags;
    private List<String> filters = new ArrayList<>();
}
