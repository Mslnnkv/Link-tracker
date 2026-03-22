package backend.academy.linktracker.bot.scrapperClient;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class LinkWithTags {

    private String link;
    private List<String> tags;
}
