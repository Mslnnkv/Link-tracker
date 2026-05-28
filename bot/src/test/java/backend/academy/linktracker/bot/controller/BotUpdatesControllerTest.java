package backend.academy.linktracker.bot.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.notification.LinkUpdateHandler;
import backend.academy.linktracker.bot.notification.http.BotUpdatesController;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

public class BotUpdatesControllerTest {

    private LinkUpdateHandler linkUpdateHandler;
    private BotUpdatesController controller;

    @BeforeEach
    void setUp() {
        linkUpdateHandler = mock(LinkUpdateHandler.class);
        controller = new BotUpdatesController(linkUpdateHandler);
    }

    @Test
    void handleUpdateDelegatesToHandler() {
        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "updated", List.of(10L, 20L));

        ResponseEntity<Void> response = controller.handleUpdate(update);

        assertEquals(HttpStatusCode.valueOf(200), response.getStatusCode());
        verify(linkUpdateHandler).handle(update);
    }
}
