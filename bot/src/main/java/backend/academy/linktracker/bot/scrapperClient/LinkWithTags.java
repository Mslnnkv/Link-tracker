package backend.academy.linktracker.bot.scrapperClient;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

//то что возвращает скраппер. это для /list
@Setter
@Getter
public class LinkWithTags {
    private String link;
    private List<String> tags;
}
