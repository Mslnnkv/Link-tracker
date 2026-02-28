package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.BotCommandsRegistrar;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class TelegramBotRunner implements ApplicationRunner {

    private final BotCommandsRegistrar botCommandsRegistrar;
    private final UpdateListener updateListener;

    @Override
    public void run(@NotNull ApplicationArguments args) {
        botCommandsRegistrar.register();

        log.atInfo()
                .setMessage("Бот запущен.")
                .addKeyValue("event", "bot_started")
                .log();
        updateListener.listenToUpdates();
    }
}
