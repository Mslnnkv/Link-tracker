package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BotCommandsRegistrar {

    private final TelegramBot bot;
    private final List<Command> commands;

    public void register() {
        BotCommand[] botCommands = getCommandArray(commands);
        SetMyCommands setMyCommands = new SetMyCommands(botCommands);

        bot.execute(setMyCommands);
    }

    private BotCommand[] getCommandArray(List<Command> commands) {

        return commands.stream().map(Command::toBotCommand).toArray(BotCommand[]::new);
    }
}
