package backend.academy.linktracker.bot.handlers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import backend.academy.linktracker.bot.command.Unknown;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TelegramUpdateHandlerTest {

    TelegramUpdateHandler telegramUpdateHandler;
    StartCommand startCommand = new StartCommand();
    HelpCommand helpCommand = new HelpCommand();
    Unknown unknown = new Unknown();

    DialogueService dialogueService;

    @BeforeEach
    void setUp() {
        dialogueService = mock(DialogueService.class);
        telegramUpdateHandler = new TelegramUpdateHandler(dialogueService);
    }

    @Test
    void startCommandTest() {
        Update update = mockUpdate(1L, "/start");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(dialogueService).processUpdate(update);
    }

    @Test
    void helpCommandTest() {
        Update update = mockUpdate(2L, "/help");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(dialogueService).processUpdate(update);
    }

    @Test
    void unknownCommandTest() {
        Update update = mockUpdate(3L, "/aaaaa");
        telegramUpdateHandler.processAllUpdates(List.of(update));

        verify(dialogueService).processUpdate(update);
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
