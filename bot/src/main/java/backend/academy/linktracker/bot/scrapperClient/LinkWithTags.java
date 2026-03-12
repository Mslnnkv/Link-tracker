package backend.academy.linktracker.bot.scrapperClient;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

// то что возвращает скраппер. это для /list
@Setter
@Getter
@AllArgsConstructor
public class LinkWithTags {
    private String link;
    private List<String> tags;
}
