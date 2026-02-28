package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.model.BotCommand;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class Command {

    private final String command;
    private final String description;
    private final String message;

    public BotCommand toBotCommand() {
        return new BotCommand(command, description);
    }
}
