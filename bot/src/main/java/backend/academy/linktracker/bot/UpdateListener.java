package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.handlers.TelegramUpdateHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class UpdateListener {

    private final TelegramBot bot;
    private final TelegramUpdateHandler telegramUpdateHandler;

    public void listenToUpdates() {
        bot.setUpdatesListener(
                updates -> {
                    telegramUpdateHandler.processAllUpdates(updates);

                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
                    log.atError().addKeyValue("exception", e.response()).log();
                });
    }
}
