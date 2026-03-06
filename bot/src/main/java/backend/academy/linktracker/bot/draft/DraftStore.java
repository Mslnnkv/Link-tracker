package backend.academy.linktracker.bot.draft;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component

public class DraftStore {
    private final Map<Long, LinkDraft> draftMap = new HashMap<>();

    public void putDraft (Long chatId, LinkDraft linkDraft)
    {
        draftMap.put(chatId, linkDraft);
    }

    public void clear (Long chatId)
    {
        draftMap.remove(chatId);
    }

    public LinkDraft getLinkDraft(Long chatId)
    {
        return draftMap.get(chatId);
    }

}

