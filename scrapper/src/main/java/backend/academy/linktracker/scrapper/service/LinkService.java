package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.MyRepository;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exeptions.ChatAlreadyExistException;
import backend.academy.linktracker.scrapper.exeptions.ChatNotExistException;

import backend.academy.linktracker.scrapper.exeptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.exeptions.LinkNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LinkService {
    private final MyRepository myRepository;
    //логика в сервисе!! тут
    public ListLinksResponse getLinks(long chatId)
    {
        if (!myRepository.chatExists(chatId))
            throw new ChatNotExistException();
        List<LinkResponse> list = myRepository.getListLinksByChatId(chatId);
        return new ListLinksResponse(list, list.size()); //может быть пустой список ссылок
    }



    public LinkResponse addLink(long chatId, AddLinkRequest request)
    {
        if (!myRepository.chatExists(chatId))
            throw new ChatNotExistException();
        String link = request.getLink();
        if (myRepository.containsLink(chatId, link))
        {
            throw new LinkAlreadyTrackedException();
        }
        LinkResponse linkResponse = new LinkResponse();
        linkResponse.setUrl(link);
        linkResponse.setTags(request.getTags());
        myRepository.addLinkByChatId(chatId, linkResponse);
        return linkResponse;
    }

    public void addChat(long id)
    {
        if (myRepository.chatExists(id))
            throw new ChatAlreadyExistException();

        myRepository.addChat(id);
    }

    public void deleteChat(long id)
    {
        if (!myRepository.chatExists(id))
            throw new ChatNotExistException();
        myRepository.deleteChat(id);
    }



    public LinkResponse removeLink(long chatId, RemoveLinkRequest request)
    {
        String link = request.getLink();

        if (!myRepository.chatExists(chatId))
            throw new ChatNotExistException();
        if (!myRepository.containsLink(chatId, link))
            throw new LinkNotFoundException();

        List<LinkResponse> list = myRepository.getListLinksByChatId(chatId);
        LinkResponse response = null;

        for (LinkResponse linkResponse: list)
        {
            if (linkResponse.getUrl().equals(link))
            {
                response = linkResponse;
                break;
                }
        }

        myRepository.removeLinkByChatId(chatId, link);

        if (response == null)
            throw new LinkNotFoundException();

        return response;
    }



}
