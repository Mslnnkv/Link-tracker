package backend.academy.linktracker.scrapper.repository;
// package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class MyRepository {

    private final Set<Long> chats = new HashSet<>();
    private final Map<Long, List<LinkResponse>> linksByChatId = new HashMap<>();
    private long nextLinkId = 1;

    public boolean chatExists(long id) {
        return chats.contains(id);
    }

    public void addChat(long id) {
        chats.add(id);
        linksByChatId.put(id, new ArrayList<>());
    }

    public void removeChat(long id) {
        chats.remove(id);
        linksByChatId.remove(id);
    }

    public List<LinkResponse> getListLinksByChatId(long chatId) {
        List<LinkResponse> list = linksByChatId.get(chatId);
        return list == null ? new ArrayList<>() : new ArrayList<>(list);
    }

    public boolean containsLink(long chatId, String link) {
        return findLink(chatId, link) != null;
    }

    public LinkResponse findLink(long chatId, String link) {
        List<LinkResponse> list = linksByChatId.get(chatId);
        if (list == null) {
            return null;
        }

        for (LinkResponse linkResponse : list) {
            if (linkResponse.getUrl().equals(link)) {
                return linkResponse;
            }
        }
        return null;
    }

    public void addLinkByChatId(long chatId, LinkResponse linkResponse) {
        linksByChatId.computeIfAbsent(chatId, id -> new ArrayList<>()).add(linkResponse);
    }

    public void removeLinkByChatId(long chatId, String link) {
        List<LinkResponse> list = linksByChatId.get(chatId);
        if (list == null) {
            return;
        }
        list.removeIf(linkResponse -> linkResponse.getUrl().equals(link));
    }

    public long generateLinkId() {
        return nextLinkId++;
    }
}
