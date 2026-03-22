package backend.academy.linktracker.bot.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DraftStoreTest {

    private DraftStore draftStore;

    @BeforeEach
    void setUp() {
        draftStore = new DraftStore();
    }

    @Test
    void saveAndReturnDraft() {
        LinkDraft draft = new LinkDraft();
        draft.setLink("https://github.com/user/repo");
        draft.setTags(List.of("work", "java"));

        draftStore.putDraft(1L, draft);

        LinkDraft result = draftStore.getLinkDraft(1L);

        assertEquals("https://github.com/user/repo", result.getLink());
        assertEquals(List.of("work", "java"), result.getTags());
    }

    @Test
    void clearDraft() {
        LinkDraft draft = new LinkDraft();
        draft.setLink("https://github.com/user/repo");

        draftStore.putDraft(1L, draft);
        draftStore.clear(1L);

        assertNull(draftStore.getLinkDraft(1L));
    }
}
