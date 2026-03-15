package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.repository.model.TrackedLink;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class TrackedLinkRepository {

    private final List<TrackedLink> links = new ArrayList<>();

    public List<TrackedLink> findAll() {
        return new ArrayList<>(links);
    }

    public void save(TrackedLink trackedLink) {
        links.add(trackedLink);
    }

    public void deleteByUrlAndChatId(String url, long chatId) {
        links.removeIf(link ->
            link.getUrl().equals(url) && link.getTgChatIds().contains(chatId)
        );
    }

    public TrackedLink findByUrlAndChatId(String url, long chatId) {
        for (TrackedLink link : links) {
            if (link.getUrl().equals(url) && link.getTgChatIds().contains(chatId)) {
                return link;
            }
        }
        return null;
    }

    public boolean existsByUrlAndChatId(String url, long chatId) {
        return findByUrlAndChatId(url, chatId) != null;
    }
}
