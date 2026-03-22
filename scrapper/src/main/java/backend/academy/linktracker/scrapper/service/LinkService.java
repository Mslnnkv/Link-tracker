package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.InMemoryLinkRepository;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.dto.TrackedLink;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final InMemoryLinkRepository inMemoryLinkRepository;
    private final TrackedLinkRepository trackedLinkRepository;

    public void addChat(long id) {
        if (inMemoryLinkRepository.chatExists(id)) {
            throw new ChatAlreadyExistException();
        }
        inMemoryLinkRepository.addChat(id);
    }

    public void removeChat(long id) {
        if (!inMemoryLinkRepository.chatExists(id)) {
            throw new ChatNotExistException();
        }
        inMemoryLinkRepository.removeChat(id);
    }

    public ListLinksResponse getLinks(long chatId) {
        if (!inMemoryLinkRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        List<LinkResponse> list = inMemoryLinkRepository.getListLinksByChatId(chatId);
        return new ListLinksResponse(list, list.size());
    }

    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        if (!inMemoryLinkRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        String link = request.link();
        if (inMemoryLinkRepository.containsLink(chatId, link)) {
            throw new LinkAlreadyTrackedException();
        }

        LinkResponse linkResponse = new LinkResponse(
                inMemoryLinkRepository.generateLinkId(),
                link,
                request.tags() == null ? new ArrayList<>() : request.tags());

        inMemoryLinkRepository.addLinkByChatId(chatId, linkResponse);

        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(linkResponse.id());
        trackedLink.setUrl(linkResponse.url());
        trackedLink.getTgChatIds().add(chatId);

        trackedLinkRepository.save(trackedLink);

        return linkResponse;
    }

    public LinkResponse removeLink(long chatId, String link) {
        if (!inMemoryLinkRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        LinkResponse foundLink = inMemoryLinkRepository.findLink(chatId, link);
        if (foundLink == null) {
            throw new LinkNotFoundException();
        }

        inMemoryLinkRepository.removeLinkByChatId(chatId, link);
        trackedLinkRepository.deleteByUrlAndChatId(link, chatId);

        return foundLink;
    }
}
