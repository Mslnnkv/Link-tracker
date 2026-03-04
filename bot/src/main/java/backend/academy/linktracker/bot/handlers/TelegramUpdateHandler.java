package backend.academy.linktracker.bot.handlers;

import backend.academy.linktracker.bot.MessageSender;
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
    private final DialogueService dialogueService;

    public void processAllUpdates(List<Update> updateList) {
        for (Update update : updateList) {

            if ((update.message() == null) || (update.message().text() == null)) continue;

            log.atInfo()
                    .setMessage("Получено обновление.")
                    .addKeyValue("event", "update_received")
                    .addKeyValue("id", update.updateId())
                    .log();

            dialogueService.processUpdate(update);
            /*long chatId = update.message().chat().id();
                        // запустить обработчик обновления, отдельный сервис с машиной состояний
                        Command command = foundCommand(update.message().text());

                        if (command != null) messageSender.sendAnswer(chatId, command.getMessage());
                        else
                            messageSender.sendAnswer(
                                    chatId, "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");
            */
            log.atInfo()
                    .setMessage("Обновление обработано.")
                    .addKeyValue("event", "command_processed")
                    .addKeyValue("chat_id", update.message().chat().id())
                    .addKeyValue("text", update.message().text())
                    .log();
        }
    }
}
