package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class ListCommand extends Command {

    private static final String COMMAND_NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок";
    private static final String MESSAGE = "Активные подписки:";

    public ListCommand() {
        super(COMMAND_NAME, DESCRIPTION, MESSAGE);
    }
}
