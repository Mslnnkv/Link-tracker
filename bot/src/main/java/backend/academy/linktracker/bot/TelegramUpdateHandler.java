package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.Command;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramUpdateHandler {

    private final MessageSender messageSender;
    private final List<Command> commandList;

    public void processUpdate(List<Update> updateList) {
        for (Update update : updateList) {

            if ((update.message() == null) || (update.message().text() == null)) continue;

            log.atInfo()
                    .setMessage("Получено обновление.")
                    .addKeyValue("event", "update_received")
                    .addKeyValue("id", update.updateId())
                    .log();

            long chatId = update.message().chat().id();
            Command command = foundCommand(update.message().text());

            if (command != null) messageSender.sendAnswer(chatId, command.getMessage());
            else
                messageSender.sendAnswer(
                        chatId, "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");

            log.atInfo()
                    .setMessage("Обновление обработано.")
                    .addKeyValue("event", "command_processed")
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("text", update.message().text())
                    .log();
        }
    }

    private Command foundCommand(String text) {
        for (Command command : commandList) {
            if (text.equals(command.getCommand())) return command;
        }

        return null;
    }
}
