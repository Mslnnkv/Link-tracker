package backend.academy.linktracker.bot.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.event.LinkUpdate;
import backend.academy.linktracker.bot.notification.LinkUpdateHandler;
import backend.academy.linktracker.bot.sender.MessageSender;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkUpdateHandlerTest {

    @Test
    void handleSendsUpdateToAllChats() {
        MessageSender messageSender = mock(MessageSender.class);
        LinkUpdateHandler handler = new LinkUpdateHandler(messageSender);

        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "updated", List.of(10L, 20L));

        handler.handle(update);

        verify(messageSender).sendAnswer(10L, "updated");
        verify(messageSender).sendAnswer(20L, "updated");
    }
}
