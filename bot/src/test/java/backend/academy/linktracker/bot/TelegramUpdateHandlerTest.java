package backend.academy.linktracker.bot;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.HelpCommand;
import backend.academy.linktracker.bot.command.StartCommand;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TelegramUpdateHandlerTest {

    MessageSender messageSender;
    TelegramUpdateHandler telegramUpdateHandler;

    @BeforeEach
    void setUp() {
        messageSender = mock(MessageSender.class);
        List<Command> commands = List.of(new HelpCommand(), new StartCommand());

        telegramUpdateHandler = new TelegramUpdateHandler(messageSender, commands);
    }

    @Test
    void startCommandTest() {
        Update update = mockUpdate(1L, "/start");
        telegramUpdateHandler.processUpdate(List.of(update));

        verify(messageSender)
                .sendAnswer(1L, "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.");
    }

    @Test
    void helpCommandTest() {
        Update update = mockUpdate(2L, "/help");
        telegramUpdateHandler.processUpdate(List.of(update));

        verify(messageSender).sendAnswer(2L, "Список команд");
    }

    @Test
    void unknownCommandTest() {
        Update update = mockUpdate(3L, "/aaaaa");
        telegramUpdateHandler.processUpdate(List.of(update));

        verify(messageSender)
                .sendAnswer(3L, "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");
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
