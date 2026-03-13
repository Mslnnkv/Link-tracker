package backend.academy.linktracker.bot.command;

import org.springframework.stereotype.Component;

@Component
public final class HelpCommand extends Command {

    private static final String helpMessage = """
        Доступные команды:
        /help - список команд
        /track - начать отслеживание ссылки
        /untrack - прекратить отслеживание ссылки
        /list - показать список отслеживаемых ссылок\
        /cancel - прервать операцию
        """;

    public HelpCommand() {
        super("/help", "Показать список команд", helpMessage);
    }
}
