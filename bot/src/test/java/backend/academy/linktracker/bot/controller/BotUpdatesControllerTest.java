package backend.academy.linktracker.bot.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.sender.MessageSender;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

public class BotUpdatesControllerTest {

    private MessageSender messageSender;
    private BotUpdatesController controller;

    @BeforeEach
    void setUp() {
        messageSender = mock(MessageSender.class);
        controller = new BotUpdatesController(messageSender);
    }

    @Test
    void sendUpdateToAllChats() {
        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "updated", List.of(10L, 20L));

        ResponseEntity<Void> response = controller.handleUpdate(update);

        assertEquals(HttpStatusCode.valueOf(200), response.getStatusCode());
        verify(messageSender).sendAnswer(10L, "По ссылке есть обновление: https://github.com/user/repo");
        verify(messageSender).sendAnswer(20L, "По ссылке есть обновление: https://github.com/user/repo");
    }
}
