package backend.academy.linktracker.scrapper.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class AddLinkRequest {
    String link;
    ArrayList<String> tags;
    List<String> filters;
}
