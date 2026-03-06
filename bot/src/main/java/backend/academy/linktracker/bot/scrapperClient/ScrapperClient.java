package backend.academy.linktracker.bot.scrapperClient;

import java.util.List;

public interface ScrapperClient {


    List<LinkWithTags> getLinks(Long chatId);

    AddLinkResult addLink(Long chatId, String link, List<String> tags);

    RemoveLinkResult removeLink(Long chatId, String link);

}
