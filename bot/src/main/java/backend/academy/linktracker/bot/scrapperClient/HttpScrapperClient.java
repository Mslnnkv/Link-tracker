package backend.academy.linktracker.bot.scrapperClient;

import org.springframework.stereotype.Component;
import java.util.List;

import static backend.academy.linktracker.bot.scrapperClient.AddLinkResult.ADDED;
import static backend.academy.linktracker.bot.scrapperClient.RemoveLinkResult.REMOVED;

@Component
public class HttpScrapperClient implements ScrapperClient{

    @Override
    public List<LinkWithTags> getLinks(Long chatId) {
        return List.of();
    }

    @Override
    public AddLinkResult addLink(Long chatId, String link, List<String> tags) {
        return ADDED;
    }

    @Override
    public RemoveLinkResult removeLink(Long chatId, String link) {
        return REMOVED;
    }
}
