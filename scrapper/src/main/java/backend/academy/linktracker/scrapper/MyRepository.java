package backend.academy.linktracker.scrapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import org.springframework.stereotype.Repository;

@Repository
public class MyRepository {
    private final List<Long> chats = new ArrayList<>();
    private final Map<Long, List<LinkResponse>> linksByChatId = new HashMap<>();

    public void addChat(long chatId){
        chats.add(chatId);
        linksByChatId.put(chatId, new ArrayList<>());
    }

    public void deleteChat(long chatId) {
        chats.remove(chatId);
        linksByChatId.remove(chatId);
    }
    public void addLinkByChatId(long chatId, LinkResponse linkResponse)
    {
        linksByChatId.get(chatId).add(linkResponse);
    }

    public List<LinkResponse> getListLinksByChatId(long chatId)
    {
        return linksByChatId.get(chatId);
    }

    public void removeLinkByChatId(long chatId, String link)
    {
        List<LinkResponse> list = linksByChatId.get(chatId);
        list.removeIf(linkResponse -> linkResponse.getUrl().equals(link));
    }

    public boolean containsLink(long chatId, String link) {
        List<LinkResponse> list = linksByChatId.get(chatId);
        for (LinkResponse linkResponse : list) {
            if (linkResponse.getUrl().equals(link)) {
                return true;
            }
        }
        return false;
    }

    public boolean chatExists(long chatId)
    {
        return(chats.contains(chatId));
    }
}
