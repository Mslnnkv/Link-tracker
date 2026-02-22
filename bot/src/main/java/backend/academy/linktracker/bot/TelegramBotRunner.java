package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.properties.BotProperties;
import backend.academy.linktracker.bot.properties.BotProperties.Command;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBotRunner implements ApplicationRunner {
    private final TelegramBot bot;
    private final TelegramUpdateHandler consumer;
    private final BotProperties botProperties;

    @Override
    public void run(@NotNull ApplicationArguments args) {
        BotCommand[] botCommandsArray = getBotCommandsArray();
        SetMyCommands setMyCommands = new SetMyCommands(botCommandsArray);

        log.info(
                "event=bot_start commands_count={}", botProperties.getCommands().size());
        BaseResponse response = bot.execute(setMyCommands);

        if (response.isOk()) log.info("event=set_my_commands ok={}", response.isOk());
        else
            log.error(
                    "event=set_my_commands ok={} error_code={} description={}",
                    response.isOk(),
                    response.errorCode(),
                    response.description());

        log.info("event=updates_listener_started");
        bot.setUpdatesListener(
                updates -> {
                    consumer.processUpdate(updates);

                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
                    log.error("event=updates_listener_error exception={}", e.response());
                });
    }

    private BotCommand[] getBotCommandsArray() {
        List<Command> commands = botProperties.getCommands();
        List<BotCommand> botCommandList = new ArrayList<>();

        for (Command command : commands) {
            botCommandList.add(getBotCommand(command));
        }

        return botCommandList.toArray(new BotCommand[0]);
    }

    private BotCommand getBotCommand(Command command) {
        return new BotCommand(command.getCommand(), command.getDescription());
    }
}
