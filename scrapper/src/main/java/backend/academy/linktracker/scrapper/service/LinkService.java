package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;

public interface LinkService {

    void addChat(long id);

    void removeChat(long id);

    ListLinksResponse getLinks(long chatId);

    LinkResponse addLink(long chatId, AddLinkRequest request);

    LinkResponse removeLink(long chatId, String link);
}
