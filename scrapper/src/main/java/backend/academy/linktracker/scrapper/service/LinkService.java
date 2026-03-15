package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotExistException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.LinkNotFoundException;

import backend.academy.linktracker.scrapper.repository.MyRepository;
import backend.academy.linktracker.scrapper.repository.TrackedLinkRepository;
import backend.academy.linktracker.scrapper.repository.model.TrackedLink;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final MyRepository myRepository;
    private final TrackedLinkRepository trackedLinkRepository;

    public void addChat(long id) {
        if (myRepository.chatExists(id)) {
            throw new ChatAlreadyExistException();
        }
        myRepository.addChat(id);
    }

    public void removeChat(long id) {
        if (!myRepository.chatExists(id)) {
            throw new ChatNotExistException();
        }
        myRepository.removeChat(id);
    }

    public ListLinksResponse getLinks(long chatId) {
        if (!myRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        List<LinkResponse> list = myRepository.getListLinksByChatId(chatId);
        return new ListLinksResponse(list, list.size());
    }

    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        if (!myRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        String link = request.getLink();
        if (myRepository.containsLink(chatId, link)) {
            throw new LinkAlreadyTrackedException();
        }

        LinkResponse linkResponse = new LinkResponse();
        linkResponse.setId(myRepository.generateLinkId());
        linkResponse.setUrl(link);
        linkResponse.setTags(request.getTags() == null ? new ArrayList<>() : request.getTags());
        linkResponse.setFilters(request.getFilters() == null ? new ArrayList<>() : request.getFilters());

        myRepository.addLinkByChatId(chatId, linkResponse);

        TrackedLink trackedLink = new TrackedLink();
        trackedLink.setId(linkResponse.getId());
        trackedLink.setUrl(linkResponse.getUrl());
        trackedLink.getTgChatIds().add(chatId);

        trackedLinkRepository.save(trackedLink);

        return linkResponse;
    }

    public LinkResponse removeLink(long chatId, String link) {
        if (!myRepository.chatExists(chatId)) {
            throw new ChatNotExistException();
        }

        LinkResponse foundLink = myRepository.findLink(chatId, link);
        if (foundLink == null) {
            throw new LinkNotFoundException();
        }

        myRepository.removeLinkByChatId(chatId, link);
        trackedLinkRepository.deleteByUrlAndChatId(link, chatId);

        return foundLink;
    }
}
