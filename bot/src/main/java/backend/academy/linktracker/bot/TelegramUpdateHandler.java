package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.properties.BotProperties;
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
    private final BotProperties botProperties;

    public void processUpdate(List<Update> updateList) {
        for (Update update : updateList) {
            if ((update.message() == null) || (update.message().text() == null)) continue;

            log.info("event=update_received id={}", update.updateId());
            long chatId = update.message().chat().id();

            switch (update.message().text()) {
                case "/help" -> {
                    messageSender.sendAnswer(chatId, botProperties.getMessages().getHelp());
                }
                case "/start" -> {
                    messageSender.sendAnswer(chatId, botProperties.getMessages().getStart());
                }
                default -> {
                    messageSender.sendAnswer(chatId, botProperties.getMessages().getUnknown());
                }
            }
            log.info(
                    "event=command_processed chat_id={}, text={}",
                    chatId,
                    update.message().text());
        }
    }
}
