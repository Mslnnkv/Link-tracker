package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class HelpCommand extends Command {

    private static final String HELP_MESSAGE = """
        Доступные команды:
        /help - список команд
        /track - начать отслеживание ссылки
        /untrack - прекратить отслеживание ссылки
        /list - показать список отслеживаемых ссылок\
        /cancel - прервать операцию
        """;
    private static final String COMMAND_NAME = "/help";
    private static final String DESCRIPTION = "Показать список команд";

    public HelpCommand() {
        super(COMMAND_NAME, DESCRIPTION, HELP_MESSAGE);
    }
}
