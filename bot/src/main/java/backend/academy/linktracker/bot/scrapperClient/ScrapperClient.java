package backend.academy.linktracker.bot.scrapperClient;

import backend.academy.linktracker.bot.dto.response.LinkResponse;
import backend.academy.linktracker.bot.dto.response.ListLinksResponse;

public interface ScrapperClient {

    void registerChat(long chatId);

    void deleteChat(long chatId);

    ListLinksResponse getLinks(Long chatId);

    LinkResponse addLink(Long chatId, LinkWithTags linkWithTags);

    LinkResponse removeLink(Long chatId, String link);
}
