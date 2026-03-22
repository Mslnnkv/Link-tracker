package backend.academy.linktracker.bot.update;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TelegramUpdateHandlerTest {

    TelegramUpdateHandler telegramUpdateHandler;
    TelegramMessageHandler telegramMessageHandler;

    @BeforeEach
    void setUp() {
        telegramMessageHandler = mock(TelegramMessageHandler.class);
        telegramUpdateHandler = new TelegramUpdateHandler(telegramMessageHandler);
    }

    @Test
    void startCommandTest() {
        Update update = mockUpdate(1L, "/start");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(telegramMessageHandler).processUpdate(update);
    }

    @Test
    void helpCommandTest() {
        Update update = mockUpdate(2L, "/help");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(telegramMessageHandler).processUpdate(update);
    }

    @Test
    void unknownCommandTest() {
        Update update = mockUpdate(3L, "/aaaaa");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(telegramMessageHandler).processUpdate(update);
    }

    private static Update mockUpdate(Long chatID, String updateText) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn(updateText);
        when(message.chat()).thenReturn(chat);
        when(message.chat().id()).thenReturn(chatID);

        return update;
    }
}
