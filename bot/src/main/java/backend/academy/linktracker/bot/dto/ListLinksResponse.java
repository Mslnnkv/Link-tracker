package backend.academy.linktracker.bot.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ListLinksResponse {

    private List<LinkResponse> links;
    private int size;
}
