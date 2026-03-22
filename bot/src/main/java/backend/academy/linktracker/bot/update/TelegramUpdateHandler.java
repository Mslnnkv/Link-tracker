package backend.academy.linktracker.bot.update;

import com.pengrad.telegrambot.model.Update;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramUpdateHandler {

    private final TelegramMessageHandler telegramMessageHandler;

    public void processAllUpdates(List<Update> updateList) {
        for (Update update : updateList) {

            if ((update.message() == null) || (update.message().text() == null)) continue;

            log.atInfo()
                    .setMessage("Получено сообщение от пользователя.")
                    .addKeyValue("event", "update_received")
                    .addKeyValue("update_id", update.updateId())
                    .addKeyValue("chat_id", update.message().chat().id())
                    .log();

            telegramMessageHandler.processUpdate(update);

            log.atInfo()
                    .setMessage("Сообщение обработано")
                    .addKeyValue("event", "command_processed")
                    .addKeyValue("update_id", update.updateId())
                    .addKeyValue("chat_id", update.message().chat().id())
                    .addKeyValue("text", update.message().text())
                    .log();
        }
    }
}
